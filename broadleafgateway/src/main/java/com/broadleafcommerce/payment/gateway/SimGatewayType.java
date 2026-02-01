package com.broadleafcommerce.payment.gateway;

import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;

/**
 * GATEWAY TYPE - Unique identifier for our simulated gateway.
 * 
 * WHY THIS CLASS?
 * - Broadleaf uses this to match Payments to the correct gateway implementation
 * - Every Payment has a "gatewayType" field
 * - Broadleaf looks up which service handles that type
 * 
 * IMPORTANT:
 * - The name() value MUST match what you configure in CartOperationServices
 * - This string links everything together
 * 
 * Citation:
 * https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module#gateway_type_the_gatewaytypeaware_interface
 */
public class SimGatewayType implements PaymentGatewayType {

    /** The unique gateway type string - use this everywhere */
    public static final String TYPE_NAME = "SIM_GATEWAY";

    /** Singleton instance */
    public static final SimGatewayType INSTANCE = new SimGatewayType();

    @Override
    public String name() {
        return TYPE_NAME;
    }

    @Override
    public String getFriendlyName() {
        return "Simulated Payment Gateway";
    }
}
