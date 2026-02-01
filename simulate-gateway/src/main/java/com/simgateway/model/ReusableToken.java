package com.simgateway.model;

import java.time.Instant;

/**
 * Represents a reusable payment token for recurring charges.
 * 
 * WHY THIS CLASS?
 * - When a customer pays, we can create a "token" representing their card
 * - This token can be reused later without the customer entering card details
 * again
 * - Essential for subscriptions and recurring billing
 * 
 * REAL WORLD EXAMPLE:
 * - Stripe: This would be a "PaymentMethod" ID (pm_xxx)
 * - PayPal: This would be a "Billing Agreement" ID
 * 
 * The token is SAFE to store because it's NOT the actual card number.
 * Only this gateway can use it to charge the card.
 */
public record ReusableToken(
        /** The token value (e.g., "TOK-ABC123") - safe to store */
        String tokenValue,

        /** Customer this token belongs to */
        String customerId,

        /** Display info like "Visa ****1234" */
        String displayInfo,

        /** When this token was created */
        Instant createdAt) {
}
