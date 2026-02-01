package com.broadleafcommerce.payment.gateway;

import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.PaymentValidationRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentValidationResponse;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayPaymentValidator;

/**
 * PAYMENT VALIDATOR - Validates payment data before transactions.
 * 
 * WHY THIS CLASS?
 * - Broadleaf calls this before executing transactions
 * - Ensures the Payment object has required data
 * - Prevents invalid requests from going to the gateway
 * 
 * For this PoC, we do minimal validation.
 * 
 * Citation:
 * https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components#core_service_interfaces
 */
@Service("simGatewayPaymentValidator")
public class SimGatewayPaymentValidator implements PaymentGatewayPaymentValidator {

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimGatewayType.INSTANCE;
    }

    @Override
    public PaymentValidationResponse validate(PaymentValidationRequest request) {
        PaymentValidationResponse response = new PaymentValidationResponse();
        response.setValid(true); // Accept all for PoC

        // In real implementation, you would check:
        // - Payment object exists
        // - Required properties are set (token, etc.)

        if (request.getPayment() == null) {
            response.setValid(false);
            response.addValidationError("MISSING_PAYMENT", "Payment object is required");
        }

        return response;
    }
}
