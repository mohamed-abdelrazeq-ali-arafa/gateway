package com.broadleafcommerce.payment.gateway;

import java.math.BigDecimal;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.broadleafcommerce.paymentgateway.domain.PaymentRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentResponse;
import com.broadleafcommerce.paymentgateway.domain.enums.DefaultTransactionTypes;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayTransactionService;

/**
 * TRANSACTION SERVICE - The heart of the integration.
 * 
 * WHY THIS CLASS?
 * - Broadleaf calls this when it needs to charge/refund a customer
 * - We translate Broadleaf's request into HTTP calls to our simulate-gateway
 * - We translate the response back to Broadleaf's format
 * 
 * WHAT IT DOES:
 * - authorizeAndCapture() -> HTTP POST to simulate-gateway
 * /api/authorize-and-capture
 * - refund() -> HTTP POST to simulate-gateway /api/refund
 * 
 * IMPORTANT RULE (from Broadleaf docs):
 * "Exceptions should never come out of PaymentGatewayTransactionService.
 * Instead, return a PaymentResponse."
 * 
 * Citation:
 * https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components#core_service_interfaces
 */
@Service("simGatewayTransactionService")
public class SimGatewayTransactionService implements PaymentGatewayTransactionService {

    private static final Logger log = LoggerFactory.getLogger(SimGatewayTransactionService.class);

    /** URL of the simulate-gateway service */
    @Value("${simgateway.base-url:http://localhost:8086}")
    private String gatewayBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimGatewayType.INSTANCE;
    }

    /**
     * AUTHORIZE AND CAPTURE - Charge the customer.
     * 
     * Broadleaf calls this when checkout completes.
     * We call the simulate-gateway's /api/authorize-and-capture endpoint.
     */
    @Override
    public PaymentResponse authorizeAndCapture(PaymentRequest request) {
        log.info("Processing AUTHORIZE_AND_CAPTURE for payment: {}", request.getPaymentId());

        try {
            // Build request to simulate-gateway
            Map<String, Object> body = Map.of(
                    "amount", request.getTransactionTotal(),
                    "currency", request.getCurrencyCode() != null ? request.getCurrencyCode().getCurrencyCode() : "USD",
                    "customerId", getCustomerId(request),
                    "paymentId", request.getPaymentId(),
                    "createReusableToken", request.isCreateMultiUseToken());

            // Call simulate-gateway
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    gatewayBaseUrl + "/api/authorize-and-capture",
                    body,
                    Map.class);

            Map<String, Object> result = response.getBody();

            // Build PaymentResponse
            PaymentResponse paymentResponse = new PaymentResponse();
            paymentResponse.paymentId(request.getPaymentId());
            paymentResponse.transactionReferenceId(request.getTransactionReferenceId());
            paymentResponse.transactionType(DefaultTransactionTypes.AUTHORIZE_AND_CAPTURE);
            paymentResponse.amount(request.getTransactionTotal());

            if (Boolean.TRUE.equals(result.get("success"))) {
                paymentResponse.successful(true);
                paymentResponse.gatewayTransactionId((String) result.get("transactionId"));
                paymentResponse.gatewayResponseCode("SUCCESS");
                paymentResponse.message((String) result.get("message"));
                paymentResponse.rawResponse(result.toString());

                // Store reusable token if returned
                String reusableToken = (String) result.get("reusableToken");
                if (reusableToken != null) {
                    paymentResponse.paymentMethodProperties("REUSABLE_TOKEN", reusableToken);
                    log.info("Received reusable token: {}", reusableToken);
                }
            } else {
                paymentResponse.successful(false);
                paymentResponse.message((String) result.get("message"));
            }

            return paymentResponse;

        } catch (Exception e) {
            log.error("AUTHORIZE_AND_CAPTURE failed", e);
            return buildErrorResponse(request, "Transaction failed: " + e.getMessage());
        }
    }

    /**
     * REFUND - Return money to the customer.
     * 
     * Broadleaf calls this when an order is cancelled or returned.
     * We call the simulate-gateway's /api/refund endpoint.
     */
    @Override
    public PaymentResponse refund(PaymentRequest request) {
        log.info("Processing REFUND for payment: {}", request.getPaymentId());

        try {
            // Get original transaction ID from request
            String originalTxnId = (String) request.getAdditionalField("GATEWAY_TRANSACTION_ID");
            if (originalTxnId == null) {
                return buildErrorResponse(request, "Missing original transaction ID");
            }

            // Build request to simulate-gateway
            Map<String, Object> body = Map.of(
                    "originalTransactionId", originalTxnId,
                    "amount", request.getTransactionTotal());

            // Call simulate-gateway
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    gatewayBaseUrl + "/api/refund",
                    body,
                    Map.class);

            Map<String, Object> result = response.getBody();

            // Build PaymentResponse
            PaymentResponse paymentResponse = new PaymentResponse();
            paymentResponse.paymentId(request.getPaymentId());
            paymentResponse.transactionReferenceId(request.getTransactionReferenceId());
            paymentResponse.transactionType(DefaultTransactionTypes.REFUND);
            paymentResponse.amount(request.getTransactionTotal());

            if (Boolean.TRUE.equals(result.get("success"))) {
                paymentResponse.successful(true);
                paymentResponse.gatewayTransactionId((String) result.get("refundTransactionId"));
                paymentResponse.gatewayResponseCode("SUCCESS");
                paymentResponse.message((String) result.get("message"));
            } else {
                paymentResponse.successful(false);
                paymentResponse.message((String) result.get("message"));
            }

            return paymentResponse;

        } catch (Exception e) {
            log.error("REFUND failed", e);
            return buildErrorResponse(request, "Refund failed: " + e.getMessage());
        }
    }

    // Not supported operations - return error response

    @Override
    public PaymentResponse authorize(PaymentRequest request) {
        return buildErrorResponse(request, "AUTHORIZE not supported - use AUTHORIZE_AND_CAPTURE");
    }

    @Override
    public PaymentResponse capture(PaymentRequest request) {
        return buildErrorResponse(request, "CAPTURE not supported - use AUTHORIZE_AND_CAPTURE");
    }

    @Override
    public PaymentResponse reverseAuthorize(PaymentRequest request) {
        return buildErrorResponse(request, "REVERSE_AUTHORIZE not supported");
    }

    @Override
    public PaymentResponse detachedCredit(PaymentRequest request) {
        return buildErrorResponse(request, "DETACHED_CREDIT not supported");
    }

    private String getCustomerId(PaymentRequest request) {
        Object customerId = request.getAdditionalField("CUSTOMER_ID");
        return customerId != null ? customerId.toString() : "unknown";
    }

    private PaymentResponse buildErrorResponse(PaymentRequest request, String message) {
        PaymentResponse response = new PaymentResponse();
        response.successful(false);
        response.message(message);
        response.paymentId(request.getPaymentId());
        response.transactionReferenceId(request.getTransactionReferenceId());
        return response;
    }
}
