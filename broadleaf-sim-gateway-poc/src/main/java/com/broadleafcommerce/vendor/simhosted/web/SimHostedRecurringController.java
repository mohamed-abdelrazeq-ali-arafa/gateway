package com.broadleafcommerce.vendor.simhosted.web;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.broadleafcommerce.payment.service.gateway.SimHostedGatewayTransactionService;
import com.broadleafcommerce.paymentgateway.domain.PaymentRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentResponse;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedMessageConstants;

/**
 * REST controller for triggering recurring/off-session charges.
 * 
 * This endpoint allows testing the recurring charge flow without browser
 * interaction.
 * In production, this would be called by a scheduler or subscription service.
 */
@RestController
@RequestMapping("/recurring")
public class SimHostedRecurringController {

    private static final Logger log = LoggerFactory.getLogger(SimHostedRecurringController.class);

    private final SimHostedGatewayTransactionService transactionService;

    public SimHostedRecurringController(SimHostedGatewayTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Trigger an off-session recurring charge using a saved reusable token.
     * 
     * Request body:
     * {
     * "reusableToken": "TOK-xxx",
     * "amount": 29.99,
     * "paymentId": "payment-123",
     * "customerId": "customer-456"
     * }
     */
    @PostMapping("/charge-now")
    public ResponseEntity<RecurringChargeResponse> chargeNow(@RequestBody RecurringChargeRequest request) {
        log.info("Processing recurring charge: token={}, amount={}",
                request.reusableToken(), request.amount());

        // Build PaymentRequest for the recurring charge
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.paymentId(request.paymentId());
        paymentRequest.transactionTotal(request.amount());
        paymentRequest.transactionReferenceId("RECURRING-" + System.currentTimeMillis());
        paymentRequest.additionalField(SimHostedMessageConstants.REUSABLE_TOKEN, request.reusableToken());
        paymentRequest.additionalField(SimHostedMessageConstants.CUSTOMER_ID, request.customerId());

        // Execute the charge via transaction service
        PaymentResponse response = transactionService.authorizeAndCapture(paymentRequest);

        RecurringChargeResponse result = new RecurringChargeResponse(
                response.isSuccessful(),
                response.getGatewayTransactionId(),
                response.getMessage(),
                request.amount());

        if (response.isSuccessful()) {
            log.info("Recurring charge successful: txnId={}", response.getGatewayTransactionId());
            return ResponseEntity.ok(result);
        } else {
            log.warn("Recurring charge failed: {}", response.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    public record RecurringChargeRequest(
            String reusableToken,
            BigDecimal amount,
            String paymentId,
            String customerId) {
    }

    public record RecurringChargeResponse(
            boolean success,
            String transactionId,
            String message,
            BigDecimal amount) {
    }
}
