package com.broadleafcommerce.vendor.simhosted.service;

/**
 * Message constants used in PaymentRequest/PaymentResponse additional fields.
 * 
 * Per Broadleaf docs: "Create a MessageConstants class that define the gateway 
 * specific constants that you pass between the additional fields map of the 
 * request and response DTOs to the gateway services."
 * 
 * @see <a href="https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module#use_a_messageconstants_class">MessageConstants Docs</a>
 */
public final class SimHostedMessageConstants {

    private SimHostedMessageConstants() {}

    // Request keys
    public static final String PAYMENT_TOKEN = "SIM_PAYMENT_TOKEN";
    public static final String CUSTOMER_ID = "SIM_CUSTOMER_ID";
    public static final String REUSABLE_TOKEN = "SIM_REUSABLE_TOKEN";
    
    // Response keys
    public static final String GATEWAY_TRANSACTION_ID = "SIM_GATEWAY_TXN_ID";
    public static final String REFUND_ID = "SIM_REFUND_ID";
    
    // Hosted page keys
    public static final String STATE_PARAM = "state";
    public static final String AMOUNT_PARAM = "amount";
    public static final String CURRENCY_PARAM = "currency";
    public static final String RETURN_URL_PARAM = "returnUrl";
    public static final String CANCEL_URL_PARAM = "cancelUrl";
    
    // Return parameters
    public static final String TXN_ID_PARAM = "txnId";
    public static final String TOKEN_PARAM = "token";
    public static final String STATUS_PARAM = "status";
    public static final String SIGNATURE_PARAM = "sig";
}
