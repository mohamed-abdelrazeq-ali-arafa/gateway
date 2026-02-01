package com.broadleafcommerce.payment.service.gateway;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.PaymentRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentResponse;
import com.broadleafcommerce.paymentgateway.domain.enums.DefaultTransactionTypes;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayTransactionService;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedMessageConstants;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedTransactionStore;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedTransactionStore.ReusableToken;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedTransactionStore.TransactionRecord;

/**
 * PaymentGatewayTransactionService implementation for Simulated Hosted Gateway.
 * 
 * Per Broadleaf docs: "Implementations of this interface are responsible for
 * making API calls with the payment gateway to execute payment transactions."
 * 
 * Per Broadleaf docs: "Exceptions should never come out of the
 * PaymentGatewayTransactionService. Instead, return a PaymentResponse."
 * 
 * @see <a href=
 *      "https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components#core_service_interfaces">Key
 *      Components Docs</a>
 */
@Service("simHostedGatewayTransactionService")
public class SimHostedGatewayTransactionService implements PaymentGatewayTransactionService {

    private static final Logger log = LoggerFactory.getLogger(SimHostedGatewayTransactionService.class);

    private final SimHostedTransactionStore transactionStore;

    public SimHostedGatewayTransactionService(SimHostedTransactionStore transactionStore) {
        this.transactionStore = transactionStore;
    }

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimHostedGatewayType.INSTANCE;
    }

    @Override
    public PaymentResponse authorize(PaymentRequest request) {
        // PoC only supports combined AUTHORIZE_AND_CAPTURE
        return buildUnsupportedResponse(request, "AUTHORIZE");
    }

    @Override
    public PaymentResponse capture(PaymentRequest request) {
        // PoC only supports combined AUTHORIZE_AND_CAPTURE
        return buildUnsupportedResponse(request, "CAPTURE");
    }

    @Override
    public PaymentResponse authorizeAndCapture(PaymentRequest request) {
        log.info("Processing AUTHORIZE_AND_CAPTURE for payment: {}", request.getPaymentId());

        try {
            String paymentToken = (String) request.getAdditionalField(SimHostedMessageConstants.PAYMENT_TOKEN);
            String reusableToken = (String) request.getAdditionalField(SimHostedMessageConstants.REUSABLE_TOKEN);
            BigDecimal amount = request.getTransactionTotal();

            // For recurring/off-session, use reusable token
            if (reusableToken != null) {
                ReusableToken token = transactionStore.getReusableToken(reusableToken);
                if (token == null) {
                    return buildFailureResponse(request, "Invalid reusable token");
                }
            }

            // Create the transaction
            TransactionRecord txn = transactionStore.createAuthorizeAndCapture(
                    request.getPaymentId(),
                    amount,
                    request.getCurrencyCode() != null ? request.getCurrencyCode().getCurrencyCode() : "USD",
                    (String) request.getAdditionalField(SimHostedMessageConstants.CUSTOMER_ID));

            // Build success response
            PaymentResponse response = new PaymentResponse();
            response.successful(true);
            response.transactionType(DefaultTransactionTypes.AUTHORIZE_AND_CAPTURE);
            response.gatewayTransactionId(txn.txnId());
            response.gatewayTransactionType("AUTHORIZE_AND_CAPTURE");
            response.gatewayResponseCode("SUCCESS");
            response.amount(amount);
            response.message("Simulated AUTHORIZE_AND_CAPTURE successful");
            response.rawResponse("SIM_TXN:" + txn.txnId() + "|AMOUNT:" + amount);

            // Copy request identifiers to response
            response.paymentId(request.getPaymentId());
            response.transactionReferenceId(request.getTransactionReferenceId());

            // Store transaction ID for future refunds
            response.responseMap(SimHostedMessageConstants.GATEWAY_TRANSACTION_ID, txn.txnId());

            // If createMultiUseToken requested, create and return reusable token
            if (request.isCreateMultiUseToken()) {
                ReusableToken newToken = transactionStore.storeReusableToken(
                        (String) request.getAdditionalField(SimHostedMessageConstants.CUSTOMER_ID),
                        "****1234" // Simulated masked card
                );
                response.paymentMethodProperties(SimHostedMessageConstants.REUSABLE_TOKEN, newToken.tokenValue());
                log.info("Created reusable token: {}", newToken.tokenValue());
            }

            log.info("AUTHORIZE_AND_CAPTURE successful: txnId={}", txn.txnId());
            return response;

        } catch (Exception e) {
            log.error("AUTHORIZE_AND_CAPTURE failed", e);
            return buildFailureResponse(request, "Transaction failed: " + e.getMessage());
        }
    }

    @Override
    public PaymentResponse refund(PaymentRequest request) {
        log.info("Processing REFUND for payment: {}", request.getPaymentId());

        try {
            String originalTxnId = (String) request
                    .getAdditionalField(SimHostedMessageConstants.GATEWAY_TRANSACTION_ID);
            if (originalTxnId == null) {
                return buildFailureResponse(request, "Missing original transaction ID for refund");
            }

            BigDecimal amount = request.getTransactionTotal();

            // Create refund (full only - validates amount matches original)
            TransactionRecord refund = transactionStore.createRefund(originalTxnId, amount);
            if (refund == null) {
                return buildFailureResponse(request, "Refund failed: transaction not found or already refunded");
            }

            // Build success response
            PaymentResponse response = new PaymentResponse();
            response.successful(true);
            response.transactionType(DefaultTransactionTypes.REFUND);
            response.gatewayTransactionId(refund.txnId());
            response.gatewayTransactionType("REFUND");
            response.gatewayResponseCode("SUCCESS");
            response.amount(amount);
            response.message("Simulated REFUND successful");
            response.rawResponse("SIM_REFUND:" + refund.txnId() + "|ORIGINAL:" + originalTxnId);

            response.paymentId(request.getPaymentId());
            response.transactionReferenceId(request.getTransactionReferenceId());
            response.responseMap(SimHostedMessageConstants.REFUND_ID, refund.txnId());

            log.info("REFUND successful: refundId={}", refund.txnId());
            return response;

        } catch (Exception e) {
            log.error("REFUND failed", e);
            return buildFailureResponse(request, "Refund failed: " + e.getMessage());
        }
    }

    @Override
    public PaymentResponse reverseAuthorize(PaymentRequest request) {
        return buildUnsupportedResponse(request, "REVERSE_AUTHORIZE");
    }

    @Override
    public PaymentResponse detachedCredit(PaymentRequest request) {
        return buildUnsupportedResponse(request, "DETACHED_CREDIT");
    }

    private PaymentResponse buildUnsupportedResponse(PaymentRequest request, String operation) {
        PaymentResponse response = new PaymentResponse();
        response.successful(false);
        response.message(operation + " not supported by this PoC gateway");
        response.paymentId(request.getPaymentId());
        return response;
    }

    private PaymentResponse buildFailureResponse(PaymentRequest request, String message) {
        PaymentResponse response = new PaymentResponse();
        response.successful(false);
        response.message(message);
        response.paymentId(request.getPaymentId());
        response.transactionReferenceId(request.getTransactionReferenceId());
        return response;
    }
}
