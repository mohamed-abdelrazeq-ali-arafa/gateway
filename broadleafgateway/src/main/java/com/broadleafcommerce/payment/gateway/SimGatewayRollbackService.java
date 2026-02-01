package com.broadleafcommerce.payment.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.PaymentRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentResponse;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayRollbackService;

/**
 * ROLLBACK SERVICE - Handles reversing transactions on failure.
 * 
 * WHY THIS CLASS?
 * - If checkout fails after payment, Broadleaf needs to undo the payment
 * - For captured payments, rollback = refund
 * - For our gateway, we delegate to the transaction service
 * 
 * Citation:
 * https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components#core_service_interfaces
 */
@Service("simGatewayRollbackService")
public class SimGatewayRollbackService implements PaymentGatewayRollbackService {

    private static final Logger log = LoggerFactory.getLogger(SimGatewayRollbackService.class);

    private final SimGatewayTransactionService transactionService;

    public SimGatewayRollbackService(SimGatewayTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimGatewayType.INSTANCE;
    }

    @Override
    public PaymentResponse rollbackAuthorize(PaymentRequest request) {
        log.info("Rollback AUTHORIZE - not applicable for this gateway");
        return buildNotApplicableResponse(request);
    }

    @Override
    public PaymentResponse rollbackCapture(PaymentRequest request) {
        log.info("Rolling back CAPTURE via refund");
        return transactionService.refund(request);
    }

    @Override
    public PaymentResponse rollbackAuthorizeAndCapture(PaymentRequest request) {
        log.info("Rolling back AUTHORIZE_AND_CAPTURE via refund");
        return transactionService.refund(request);
    }

    @Override
    public PaymentResponse rollbackRefund(PaymentRequest request) {
        log.warn("Cannot rollback a REFUND");
        return buildNotApplicableResponse(request);
    }

    private PaymentResponse buildNotApplicableResponse(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        response.successful(false);
        response.message("Rollback not applicable");
        response.paymentId(request.getPaymentId());
        return response;
    }
}
