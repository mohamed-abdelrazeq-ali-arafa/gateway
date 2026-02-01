package com.simgateway.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import com.simgateway.model.ReusableToken;
import com.simgateway.model.Transaction;
import com.simgateway.service.TransactionStore;

/**
 * HOSTED PAYMENT PAGE Controller.
 * 
 * WHY HOSTED PAGE?
 * - Some payment gateways (like PayPal, some Stripe modes) redirect customers
 * to THEIR website to enter card details
 * - This is more secure because card data never touches your server
 * - After payment, customer is redirected back to your site
 * 
 * FLOW:
 * 1. Customer clicks "Pay" on your checkout
 * 2. Browser redirects to this hosted page (GET /hosted/pay)
 * 3. Customer sees payment form and clicks "Pay Now"
 * 4. Form submits to POST /hosted/process
 * 5. We create transaction and redirect back to merchant's returnUrl
 * 
 * SECURITY:
 * - We sign the return URL parameters to prevent tampering
 * - Merchant verifies signature before trusting the result
 */
@Controller
@RequestMapping("/hosted")
public class HostedPaymentController {

    private static final Logger log = LoggerFactory.getLogger(HostedPaymentController.class);

    @Value("${gateway.signing-secret}")
    private String signingSecret;

    private final TransactionStore store;

    public HostedPaymentController(TransactionStore store) {
        this.store = store;
    }

    /**
     * Display the hosted payment page.
     * 
     * Query Parameters:
     * - amount: Payment amount
     * - currency: Currency code (default: USD)
     * - paymentId: Merchant's payment ID
     * - customerId: Customer ID
     * - returnUrl: Where to redirect after payment
     * - cancelUrl: Where to redirect if cancelled
     */
    @GetMapping("/pay")
    public String showPaymentPage(
            @RequestParam String amount,
            @RequestParam(defaultValue = "USD") String currency,
            @RequestParam String paymentId,
            @RequestParam(required = false) String customerId,
            @RequestParam String returnUrl,
            @RequestParam(required = false) String cancelUrl,
            Model model) {

        log.info("Showing hosted payment page: amount={} {}", amount, currency);

        model.addAttribute("amount", amount);
        model.addAttribute("currency", currency);
        model.addAttribute("paymentId", paymentId);
        model.addAttribute("customerId", customerId != null ? customerId : "guest");
        model.addAttribute("returnUrl", returnUrl);
        model.addAttribute("cancelUrl", cancelUrl != null ? cancelUrl : returnUrl);

        return "payment-page"; // Thymeleaf template
    }

    /**
     * Process the payment form submission.
     * 
     * Creates transaction and redirects back to merchant.
     */
    @PostMapping("/process")
    public RedirectView processPayment(
            @RequestParam String amount,
            @RequestParam String currency,
            @RequestParam String paymentId,
            @RequestParam String customerId,
            @RequestParam String returnUrl,
            @RequestParam String action) {

        if ("cancel".equals(action)) {
            log.info("Payment cancelled by user");
            String redirectUrl = returnUrl +
                    "?status=CANCELLED" +
                    "&paymentId=" + paymentId +
                    "&sig=" + sign("CANCELLED", paymentId);
            return new RedirectView(redirectUrl);
        }

        // Create the transaction
        Transaction txn = store.createCapture(
                new java.math.BigDecimal(amount),
                currency,
                customerId,
                paymentId);

        // Create reusable token for future charges
        ReusableToken token = store.createToken(customerId, "Visa ****1234");

        log.info("Payment successful: txnId={}, token={}", txn.transactionId(), token.tokenValue());

        // Build return URL with signed parameters
        String redirectUrl = returnUrl +
                "?status=SUCCESS" +
                "&transactionId=" + txn.transactionId() +
                "&token=" + token.tokenValue() +
                "&paymentId=" + paymentId +
                "&sig=" + sign(txn.transactionId(), paymentId);

        return new RedirectView(redirectUrl);
    }

    /**
     * Create a signature to verify return URL wasn't tampered with.
     */
    private String sign(String value1, String value2) {
        try {
            String data = value1 + "|" + value2 + "|" + signingSecret;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash).substring(0, 16);
        } catch (Exception e) {
            return "INVALID";
        }
    }
}
