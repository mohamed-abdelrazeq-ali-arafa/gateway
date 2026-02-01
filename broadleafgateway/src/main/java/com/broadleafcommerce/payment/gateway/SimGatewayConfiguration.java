package com.broadleafcommerce.payment.gateway;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.enums.DefaultTransactionTypes;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.domain.enums.TransactionType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayConfiguration;

/**
 * GATEWAY CONFIGURATION - Declares what operations this gateway supports.
 * 
 * WHY THIS CLASS?
 * - Tells Broadleaf what this gateway can do
 * - Broadleaf checks this before attempting operations
 * - Prevents errors from calling unsupported operations
 * 
 * THIS GATEWAY SUPPORTS:
 * - AUTHORIZE_AND_CAPTURE (combined auth+capture)
 * - REFUND (full refund only)
 * 
 * THIS GATEWAY DOES NOT SUPPORT:
 * - Separate AUTHORIZE/CAPTURE
 * - Partial refunds
 * - REVERSE_AUTH
 * 
 * Citation:
 * https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components#core_service_interfaces
 */
@Service("simGatewayConfiguration")
public class SimGatewayConfiguration implements PaymentGatewayConfiguration {

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimGatewayType.INSTANCE;
    }

    @Override
    public Set<TransactionType> getSupportedTransactionTypes() {
        // Only AUTHORIZE_AND_CAPTURE and REFUND
        return Set.of(
                DefaultTransactionTypes.AUTHORIZE_AND_CAPTURE,
                DefaultTransactionTypes.REFUND);
    }

    @Override
    public boolean isPerformAuthorizeAndCapture() {
        // TRUE = Use combined auth+capture (not separate authorize then capture)
        return true;
    }

    @Override
    public boolean handlesAuthorize() {
        return false; // We don't do separate authorize
    }

    @Override
    public boolean handlesCapture() {
        return false; // We don't do separate capture
    }

    @Override
    public boolean handlesAuthorizeAndCapture() {
        return true; // YES - combined auth+capture
    }

    @Override
    public boolean handlesReverseAuthorize() {
        return false; // Not supported
    }

    @Override
    public boolean handlesRefund() {
        return true; // YES - full refunds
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
        return false; // Only one full refund
    }

    @Override
    public boolean handlesDetachedCredit() {
        return false;
    }
}
