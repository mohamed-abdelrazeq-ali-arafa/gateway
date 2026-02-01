package com.simgateway.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.simgateway.model.ReusableToken;
import com.simgateway.model.Transaction;

/**
 * In-memory storage for transactions and tokens.
 * 
 * WHY IN-MEMORY?
 * - Simplicity for this PoC (no database setup needed)
 * - Data is lost when the service restarts
 * - In production, you'd use a real database
 * 
 * WHAT IT STORES:
 * - Transactions: All payments and refunds
 * - Tokens: Reusable tokens for recurring charges
 */
@Service
public class TransactionStore {

    private static final Logger log = LoggerFactory.getLogger(TransactionStore.class);

    /** Map of transactionId -> Transaction */
    private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();

    /** Map of tokenValue -> ReusableToken */
    private final Map<String, ReusableToken> tokens = new ConcurrentHashMap<>();

    /**
     * Create an AUTHORIZE_AND_CAPTURE transaction.
     * This is like when a customer successfully pays.
     */
    public Transaction createCapture(BigDecimal amount, String currency,
            String customerId, String paymentId) {

        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Transaction txn = Transaction.createSuccess(
                txnId, "AUTHORIZE_AND_CAPTURE", amount, currency, customerId, paymentId);

        transactions.put(txnId, txn);
        log.info("Created CAPTURE transaction: {}", txnId);
        return txn;
    }

    /**
     * Create a REFUND transaction for a previous capture.
     * Returns null if original transaction not found or already refunded.
     */
    public Transaction createRefund(String originalTxnId, BigDecimal amount) {
        Transaction original = transactions.get(originalTxnId);

        if (original == null) {
            log.warn("Cannot refund: transaction {} not found", originalTxnId);
            return null;
        }

        if (original.refundTransactionId() != null) {
            log.warn("Cannot refund: transaction {} already refunded", originalTxnId);
            return null;
        }

        // Create refund transaction
        String refundId = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Transaction refund = new Transaction(
                refundId, "REFUND", amount, original.currency(),
                original.customerId(), original.paymentId(), Instant.now(), "SUCCESS", null);

        // Link original to refund
        Transaction updated = new Transaction(
                original.transactionId(), original.type(), original.amount(), original.currency(),
                original.customerId(), original.paymentId(), original.createdAt(),
                original.status(), refundId);

        transactions.put(originalTxnId, updated);
        transactions.put(refundId, refund);

        log.info("Created REFUND transaction: {} for original: {}", refundId, originalTxnId);
        return refund;
    }

    /**
     * Store a reusable token for recurring payments.
     */
    public ReusableToken createToken(String customerId, String displayInfo) {
        String tokenValue = "TOK-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        ReusableToken token = new ReusableToken(tokenValue, customerId, displayInfo, Instant.now());
        tokens.put(tokenValue, token);
        log.info("Created reusable token: {} for customer: {}", tokenValue, customerId);
        return token;
    }

    /**
     * Get a token by its value.
     */
    public ReusableToken getToken(String tokenValue) {
        return tokens.get(tokenValue);
    }

    /**
     * Get a transaction by ID.
     */
    public Transaction getTransaction(String transactionId) {
        return transactions.get(transactionId);
    }
}
