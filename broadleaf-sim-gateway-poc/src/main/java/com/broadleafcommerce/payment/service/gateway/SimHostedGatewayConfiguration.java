package com.broadleafcommerce.payment.service.gateway;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.enums.DefaultTransactionTypes;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.domain.enums.TransactionType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayConfiguration;

/**
 * PaymentGatewayConfiguration implementation for Simulated Hosted Gateway.
 * 
 * Per Broadleaf docs: "Implementations of this interface declare the supported
 * transaction types & features for the gateway."
 * 
 * This PoC supports ONLY:
 * - AUTHORIZE_AND_CAPTURE
 * - REFUND (full only)
 * 
 * @see <a href=
 *      "https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components#core_service_interfaces">Key
 *      Components Docs</a>
 */
@Service("simHostedGatewayConfiguration")
public class SimHostedGatewayConfiguration implements PaymentGatewayConfiguration {

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimHostedGatewayType.INSTANCE;
    }

    @Override
    public Set<TransactionType> getSupportedTransactionTypes() {
        return Set.of(
                DefaultTransactionTypes.AUTHORIZE_AND_CAPTURE,
                DefaultTransactionTypes.REFUND);
    }

    @Override
    public boolean isPerformAuthorizeAndCapture() {
        // Per Broadleaf docs: "If this is true, then the system will initiate
        // a payment transaction using PaymentTransactionType.AUTHORIZE_AND_CAPTURE"
        return true;
    }

    @Override
    public boolean handlesAuthorize() {
        return false; // PoC only handles combined AUTHORIZE_AND_CAPTURE
    }

    @Override
    public boolean handlesCapture() {
        return false; // PoC only handles combined AUTHORIZE_AND_CAPTURE
    }

    @Override
    public boolean handlesAuthorizeAndCapture() {
        return true;
    }

    @Override
    public boolean handlesReverseAuthorize() {
        return false; // PoC does not implement
    }

    @Override
    public boolean handlesRefund() {
        return true;
    }

    @Override
    public boolean handlesPartialCapture() {
        return false;
    }

    @Override
    public boolean handlesMultipleCapture() {
        return false;
    }

    @Override
    public boolean handlesMultipleRefund() {
        return false; // PoC only handles full refund once
    }

    @Override
    public boolean handlesDetachedCredit() {
        return false;
    }
}
