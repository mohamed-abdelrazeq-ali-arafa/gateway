package com.simgateway.controller;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.simgateway.model.ReusableToken;
import com.simgateway.model.Transaction;
import com.simgateway.service.TransactionStore;

/**
 * REST API for processing payment transactions.
 * 
 * WHY THIS CONTROLLER?
 * - Exposes payment operations as HTTP endpoints
 * - Broadleaf will call these endpoints to process payments
 * - Mimics what a real gateway API would look like
 * 
 * ENDPOINTS:
 * - POST /api/authorize-and-capture : Process a payment
 * - POST /api/refund : Refund a previous payment
 * - POST /api/charge-token : Charge using a saved token (recurring)
 * - GET /api/transaction/{id} : Get transaction details
 */
@RestController
@RequestMapping("/api")
public class TransactionController {

    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);

    private final TransactionStore store;

    public TransactionController(TransactionStore store) {
        this.store = store;
    }

    /**
     * AUTHORIZE AND CAPTURE a payment.
     * This is the main payment endpoint - charges the customer.
     * 
     * Called when: Customer completes checkout
     * Returns: Transaction ID and optional reusable token
     */
    @PostMapping("/authorize-and-capture")
    public ResponseEntity<CaptureResponse> authorizeAndCapture(@RequestBody CaptureRequest request) {
        log.info("Processing AUTHORIZE_AND_CAPTURE: amount={}, customerId={}",
                request.amount(), request.customerId());

        // Create the transaction
        Transaction txn = store.createCapture(
                request.amount(),
                request.currency() != null ? request.currency() : "USD",
                request.customerId(),
                request.paymentId());

        // Create reusable token if requested (for recurring payments)
        ReusableToken token = null;
        if (request.createReusableToken()) {
            token = store.createToken(request.customerId(), "Visa ****1234");
        }

        return ResponseEntity.ok(new CaptureResponse(
                true,
                txn.transactionId(),
                "Payment successful",
                token != null ? token.tokenValue() : null));
    }

    /**
     * REFUND a previous payment.
     * Returns money to the customer.
     * 
     * Called when: Order is cancelled or returned
     * Requires: Original transaction ID
     */
    @PostMapping("/refund")
    public ResponseEntity<RefundResponse> refund(@RequestBody RefundRequest request) {
        log.info("Processing REFUND: originalTxnId={}, amount={}",
                request.originalTransactionId(), request.amount());

        Transaction refund = store.createRefund(request.originalTransactionId(), request.amount());

        if (refund == null) {
            return ResponseEntity.badRequest().body(new RefundResponse(
                    false, null, "Refund failed: transaction not found or already refunded"));
        }

        return ResponseEntity.ok(new RefundResponse(
                true, refund.transactionId(), "Refund successful"));
    }

    /**
     * CHARGE using a saved token.
     * For recurring/subscription payments without customer interaction.
     * 
     * Called when: Subscription renewal, or "charge again" scenario
     * Requires: Previously saved token
     */
    @PostMapping("/charge-token")
    public ResponseEntity<CaptureResponse> chargeToken(@RequestBody ChargeTokenRequest request) {
        log.info("Processing TOKEN CHARGE: token={}, amount={}",
                request.tokenValue(), request.amount());

        // Verify token exists
        ReusableToken token = store.getToken(request.tokenValue());
        if (token == null) {
            return ResponseEntity.badRequest().body(new CaptureResponse(
                    false, null, "Invalid token", null));
        }

        // Create transaction using token
        Transaction txn = store.createCapture(
                request.amount(),
                request.currency() != null ? request.currency() : "USD",
                token.customerId(),
                request.paymentId());

        return ResponseEntity.ok(new CaptureResponse(
                true, txn.transactionId(), "Token charge successful", null));
    }

    /**
     * Get transaction details by ID.
     */
    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<Transaction> getTransaction(@PathVariable String transactionId) {
        Transaction txn = store.getTransaction(transactionId);
        if (txn == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(txn);
    }

    // Request/Response DTOs

    public record CaptureRequest(
            BigDecimal amount,
            String currency,
            String customerId,
            String paymentId,
            boolean createReusableToken) {
    }

    public record CaptureResponse(
            boolean success,
            String transactionId,
            String message,
            String reusableToken) {
    }

    public record RefundRequest(
            String originalTransactionId,
            BigDecimal amount) {
    }

    public record RefundResponse(
            boolean success,
            String refundTransactionId,
            String message) {
    }

    public record ChargeTokenRequest(
            String tokenValue,
            BigDecimal amount,
            String currency,
            String paymentId) {
    }
}
