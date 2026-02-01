package com.broadleafcommerce.vendor.simhosted.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * In-memory storage for simulated transactions.
 * 
 * TEST-ONLY: Data is lost on restart. For PoC simplicity only.
 */
@Component
public class SimHostedTransactionStore {

    /**
     * Stores transaction records by gateway transaction ID.
     */
    private final Map<String, TransactionRecord> transactions = new ConcurrentHashMap<>();

    /**
     * Stores reusable payment tokens by token value.
     */
    private final Map<String, ReusableToken> reusableTokens = new ConcurrentHashMap<>();

    /**
     * Creates a new AUTHORIZE_AND_CAPTURE transaction.
     */
    public TransactionRecord createAuthorizeAndCapture(
            String paymentId,
            BigDecimal amount,
            String currency,
            String customerId) {

        String txnId = "SIM-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        TransactionRecord record = new TransactionRecord(
                txnId, paymentId, "AUTHORIZE_AND_CAPTURE", amount, currency,
                customerId, Instant.now(), "SUCCESS", null);
        transactions.put(txnId, record);
        return record;
    }

    /**
     * Creates a refund for an existing transaction.
     * Returns null if transaction not found or already refunded.
     */
    public TransactionRecord createRefund(String originalTxnId, BigDecimal amount) {
        TransactionRecord original = transactions.get(originalTxnId);
        if (original == null) {
            return null; // Transaction not found
        }
        if (original.refundId() != null) {
            return null; // Already refunded (prevent double refund)
        }

        String refundId = "SIM-REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        TransactionRecord refund = new TransactionRecord(
                refundId, original.paymentId(), "REFUND", amount, original.currency(),
                original.customerId(), Instant.now(), "SUCCESS", null);

        // Mark original as refunded
        TransactionRecord updated = new TransactionRecord(
                original.txnId(), original.paymentId(), original.type(), original.amount(),
                original.currency(), original.customerId(), original.timestamp(),
                original.status(), refundId);
        transactions.put(originalTxnId, updated);
        transactions.put(refundId, refund);

        return refund;
    }

    /**
     * Stores a reusable payment token.
     */
    public ReusableToken storeReusableToken(String customerId, String paymentMethodDisplay) {
        String tokenValue = "SIM-TOK-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        ReusableToken token = new ReusableToken(tokenValue, customerId, paymentMethodDisplay, Instant.now());
        reusableTokens.put(tokenValue, token);
        return token;
    }

    /**
     * Retrieves a reusable token.
     */
    public ReusableToken getReusableToken(String tokenValue) {
        return reusableTokens.get(tokenValue);
    }

    /**
     * Gets a transaction by ID.
     */
    public TransactionRecord getTransaction(String txnId) {
        return transactions.get(txnId);
    }

    // Record classes for storage
    public record TransactionRecord(
            String txnId,
            String paymentId,
            String type,
            BigDecimal amount,
            String currency,
            String customerId,
            Instant timestamp,
            String status,
            String refundId) {
    }

    public record ReusableToken(
            String tokenValue,
            String customerId,
            String paymentMethodDisplay,
            Instant createdAt) {
    }
}
