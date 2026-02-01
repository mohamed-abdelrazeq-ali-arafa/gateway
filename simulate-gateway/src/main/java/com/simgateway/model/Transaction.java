package com.simgateway.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Represents a payment transaction in our simulated gateway.
 * 
 * WHY THIS CLASS?
 * - Stores transaction details (like a real gateway's database would)
 * - Tracks transaction ID, amount, status, etc.
 * - Used for both CAPTURE and REFUND transactions
 * 
 * In a real gateway (Stripe), this would be stored in their database
 * and accessible via their API.
 */
public record Transaction(
        /** Unique ID for this transaction (e.g., "TXN-ABC123") */
        String transactionId,

        /** Type: AUTHORIZE_AND_CAPTURE or REFUND */
        String type,

        /** Amount in the transaction */
        BigDecimal amount,

        /** Currency code (e.g., "USD") */
        String currency,

        /** Customer ID from the merchant */
        String customerId,

        /** Payment ID from the merchant */
        String paymentId,

        /** When the transaction was created */
        Instant createdAt,

        /** Status: SUCCESS, FAILED, PENDING */
        String status,

        /** If this is a CAPTURE, this links to its REFUND (if any) */
        String refundTransactionId) {
    /**
     * Create a new transaction with SUCCESS status
     */
    public static Transaction createSuccess(String transactionId, String type,
            BigDecimal amount, String currency, String customerId, String paymentId) {
        return new Transaction(
                transactionId, type, amount, currency,
                customerId, paymentId, Instant.now(), "SUCCESS", null);
    }
}
