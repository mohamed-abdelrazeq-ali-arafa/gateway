package com.broadleafcommerce.payment.service.gateway;

import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.PaymentValidationRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentValidationResponse;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayPaymentValidator;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedMessageConstants;

/**
 * PaymentGatewayPaymentValidator implementation for Simulated Hosted Gateway.
 * 
 * Per Broadleaf docs: "Validator meant to ensure that
 * PaymentTransactionServices
 * Payment objects are sufficiently populated to later execute transactions via
 * the related PaymentGatewayTransactionService implementation."
 * 
 * @see <a href=
 *      "https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components#core_service_interfaces">Key
 *      Components Docs</a>
 */
@Service("simHostedGatewayPaymentValidator")
public class SimHostedGatewayPaymentValidator implements PaymentGatewayPaymentValidator {

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimHostedGatewayType.INSTANCE;
    }

    @Override
    public PaymentValidationResponse validate(PaymentValidationRequest request) {
        PaymentValidationResponse response = new PaymentValidationResponse();
        response.setValid(true);

        // For PoC: minimal validation
        // In real implementation, validate required payment method properties

        if (request.getPayment() == null) {
            response.setValid(false);
            response.addValidationError("MISSING_PAYMENT", "Payment object is required");
            return response;
        }

        // Check for payment token or reusable token
        var paymentMethodProps = request.getPayment().getPaymentMethodProperties();
        boolean hasPaymentToken = paymentMethodProps != null &&
                (paymentMethodProps.containsKey(SimHostedMessageConstants.PAYMENT_TOKEN) ||
                        paymentMethodProps.containsKey(SimHostedMessageConstants.REUSABLE_TOKEN));

        if (!hasPaymentToken && !request.getPayment().isSingleUsePaymentMethod()) {
            // For multi-use (recurring), we need a reusable token
            // This is just a warning for PoC - real impl would be stricter
        }

        return response;
    }
}
