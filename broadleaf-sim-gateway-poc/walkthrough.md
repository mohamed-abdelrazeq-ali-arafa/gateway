# Broadleaf Simulated Payment Gateway PoC — Walkthrough

## What Was Built

A complete simulated hosted (redirect) payment gateway module for Broadleaf Microservices Edition supporting:

| Operation | Status |
|-----------|--------|
| AUTHORIZE_AND_CAPTURE | ✅ Implemented |
| FULL REFUND | ✅ Implemented |
| RECURRING/OFF-SESSION | ✅ Implemented |

## Project Location

**Source Code:** `nebular-photon/broadleaf-sim-gateway-poc/`

**ZIP Archive:** `nebular-photon/broadleaf-sim-gateway-poc.zip`

## Files Created

```
broadleaf-sim-gateway-poc/
├── pom.xml                                    # Maven build file
├── README.md                                  # Quick start guide
└── src/main/
    ├── java/com/broadleafcommerce/
    │   ├── payment/service/gateway/
    │   │   ├── SimHostedGatewayType.java           # Gateway identifier
    │   │   ├── SimHostedGatewayConfiguration.java  # Transaction types supported
    │   │   ├── SimHostedGatewayTransactionService.java  # Core transaction logic
    │   │   ├── SimHostedGatewayPaymentValidator.java    # Payment validation
    │   │   └── SimHostedGatewayRollbackService.java     # Rollback handling
    │   └── vendor/simhosted/
    │       ├── SimHostedGatewayAutoConfiguration.java   # Spring Boot config
    │       ├── service/
    │       │   ├── SimHostedConfigurationProperties.java
    │       │   ├── SimHostedMessageConstants.java
    │       │   └── SimHostedTransactionStore.java  # In-memory storage
    │       └── web/
    │           ├── SimHostedPaymentPageController.java  # Hosted page
    │           └── SimHostedRecurringController.java    # Recurring charges
    └── resources/
        ├── application.yml
        ├── META-INF/spring/...AutoConfiguration.imports
        └── templates/sim-hosted-payment.html  # Payment UI

```

## Key Implementation Decisions

| Decision | Rationale | Citation |
|----------|-----------|----------|
| `isSingleUsePaymentMethod=false` for recurring | Broadleaf docs specify this property controls token reusability | [Checkout Architecture](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/checkout-payment-architecture) |
| In-memory storage | PoC simplicity; no external DB setup required | Safest assumption for PoC |
| SHA-256 signature for return params | Prevents tampering of redirect return values | Standard security practice |

## How to Test

### 1. AUTHORIZE_AND_CAPTURE

1. Add module dependency to PaymentTransactionServices
2. Configure CartOperationServices with `checkout-payment-method-options`
3. Complete checkout selecting "Simulated Hosted Gateway"
4. Click "Pay Now" on hosted page
5. **Verify:** Transaction recorded in PaymentTransactionServices

### 2. FULL REFUND

```bash
# Via Broadleaf API
POST /payments/{paymentId}/transactions/refund
```

### 3. RECURRING CHARGE

```bash
curl -X POST http://localhost:8086/recurring/charge-now \
  -H "Content-Type: application/json" \
  -d '{"reusableToken":"TOK-xxx","amount":29.99,"paymentId":"p1","customerId":"c1"}'
```

## Broadleaf Configuration Required

Add to CartOperationServices `application.yml`:

```yaml
broadleaf:
  cartoperation:
    service:
      checkout:
        checkout-payment-method-options:
          - payment-method-type: CREDIT_CARD
            payment-method-gateway-type: SIM_HOSTED_GATEWAY
        checkout-transaction-types:
          SIM_HOSTED_GATEWAY: AUTHORIZE_AND_CAPTURE
```

## Documentation Sources Used

All implementations derived from:
- [PaymentTransactionServices](https://developer.broadleafcommerce.com/services/payment-transaction-services)
- [Create Payment Gateway Module](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module)
- [Checkout Configuration](https://developer.broadleafcommerce.com/services/cart-operation-services/checkout/configuration)
- [Key Components](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components)
