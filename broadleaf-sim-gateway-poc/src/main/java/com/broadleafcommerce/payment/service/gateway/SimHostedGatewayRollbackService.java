package com.broadleafcommerce.payment.service.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.PaymentRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentResponse;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayRollbackService;

/**
 * PaymentGatewayRollbackService implementation for Simulated Hosted Gateway.
 * 
 * Per Broadleaf docs: "Implementations of this interface are responsible for
 * making API calls with the payment gateway to reverse payment transactions."
 * 
 * @see <a href=
 *      "https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components#core_service_interfaces">Key
 *      Components Docs</a>
 */
@Service("simHostedGatewayRollbackService")
public class SimHostedGatewayRollbackService implements PaymentGatewayRollbackService {

    private static final Logger log = LoggerFactory.getLogger(SimHostedGatewayRollbackService.class);

    private final SimHostedGatewayTransactionService transactionService;

    public SimHostedGatewayRollbackService(SimHostedGatewayTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimHostedGatewayType.INSTANCE;
    }

    @Override
    public PaymentResponse rollbackAuthorize(PaymentRequest request) {
        // PoC doesn't support standalone authorize, so nothing to rollback
        log.info("rollbackAuthorize called but not supported in PoC");
        return buildNotApplicableResponse(request);
    }

    @Override
    public PaymentResponse rollbackCapture(PaymentRequest request) {
        // For AUTHORIZE_AND_CAPTURE, rollback = refund
        log.info("Rolling back capture via refund for payment: {}", request.getPaymentId());
        return transactionService.refund(request);
    }

    @Override
    public PaymentResponse rollbackAuthorizeAndCapture(PaymentRequest request) {
        // Rollback = refund the captured amount
        log.info("Rolling back authorizeAndCapture via refund for payment: {}", request.getPaymentId());
        return transactionService.refund(request);
    }

    @Override
    public PaymentResponse rollbackRefund(PaymentRequest request) {
        // Cannot un-refund in this PoC
        log.warn("rollbackRefund not supported - refunds cannot be reversed");
        return buildNotApplicableResponse(request);
    }

    private PaymentResponse buildNotApplicableResponse(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        response.successful(false);
        response.message("Rollback operation not applicable for this PoC gateway");
        response.paymentId(request.getPaymentId());
        return response;
    }
}
