# Broadleaf Simulated Hosted Payment Gateway PoC

> ⚠️ **TEST-ONLY** — This is a simulated gateway for learning/testing. Never use for real payments.

## Overview

This module implements a simulated hosted (redirect) payment gateway for Broadleaf Microservices Edition.

**Supported Operations:**
- ✅ AUTHORIZE_AND_CAPTURE (combined)
- ✅ FULL REFUND (only)
- ✅ RECURRING/OFF-SESSION charges

## Quick Start

### 1. Build the Module

```bash
cd broadleaf-sim-gateway-poc
mvn clean install
```

### 2. Add to PaymentTransactionServices

Add this dependency to your PaymentTransactionServices `pom.xml`:

```xml
<dependency>
    <groupId>com.broadleafcommerce.vendor</groupId>
    <artifactId>broadleaf-sim-hosted-gateway</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 3. Configure CartOperationServices

Add to `application.yml`:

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
        payment-gateway-priorities:
          - SIM_HOSTED_GATEWAY
```

### 4. Run & Test

1. Start Broadleaf services
2. Add items to cart and proceed to checkout
3. Select "Simulated Hosted Gateway" payment
4. Complete payment on hosted page
5. Verify order completion

## Testing Recurring Charges

```bash
curl -X POST http://localhost:8086/recurring/charge-now \
  -H "Content-Type: application/json" \
  -d '{
    "reusableToken": "TOK-xxx",
    "amount": 29.99,
    "paymentId": "payment-123",
    "customerId": "customer-456"
  }'
```

## Project Structure

```
src/main/java/com/broadleafcommerce/
├── payment/service/gateway/
│   ├── SimHostedGatewayType.java
│   ├── SimHostedGatewayConfiguration.java
│   ├── SimHostedGatewayTransactionService.java
│   ├── SimHostedGatewayPaymentValidator.java
│   └── SimHostedGatewayRollbackService.java
└── vendor/simhosted/
    ├── SimHostedGatewayAutoConfiguration.java
    ├── service/
    │   ├── SimHostedConfigurationProperties.java
    │   ├── SimHostedTransactionStore.java
    │   └── SimHostedMessageConstants.java
    └── web/
        ├── SimHostedPaymentPageController.java
        └── SimHostedRecurringController.java
```

## Documentation Citations

All implementations follow official Broadleaf documentation:
- [PaymentTransactionServices](https://developer.broadleafcommerce.com/services/payment-transaction-services)
- [Create a Payment Gateway Module](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module)
- [Checkout Configuration](https://developer.broadleafcommerce.com/services/cart-operation-services/checkout/configuration)

## License

TEST-ONLY — For educational purposes.
