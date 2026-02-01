# Broadleaf Microservices Edition: Simulated Hosted Payment Gateway PoC

## ZERO → HERO Implementation Guide

> **TEST-ONLY** — This simulated gateway is for learning/testing only. Never use for real payments.

---

## 1. Executive Summary

This PoC implements a **simulated hosted (redirect) payment gateway** for Broadleaf Microservices Edition supporting:

| Operation | Description |
|-----------|-------------|
| **AUTHORIZE_AND_CAPTURE** | Combined auth+capture in one transaction |
| **FULL REFUND** | Refund entire captured amount (no partial) |
| **RECURRING/OFF-SESSION** | Re-charge using saved multi-use token |

---

## 2. Concepts & Terminology

### Broadleaf Payment Concepts

| Term | Definition | Citation |
|------|------------|----------|
| **PaymentTransactionServices** | Microservice responsible for executing payment transactions and storing Payment/PaymentTransaction data | [PTS Docs](https://developer.broadleafcommerce.com/services/payment-transaction-services) |
| **Payment** | Entity storing payment method details, amount, and gateway type | [Checkout Architecture](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/checkout-payment-architecture) |
| **PaymentTransaction** | Record of a transaction execution (auth, capture, refund) | [PTS Docs](https://developer.broadleafcommerce.com/services/payment-transaction-services) |
| **gatewayType** | String identifier matching Payment to correct gateway implementation | [Create Gateway Module](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module#gateway_type_the_gatewaytypeaware_interface) |
| **isSingleUsePaymentMethod** | When `false`, token can be reused for recurring charges | [Checkout Architecture](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/checkout-payment-architecture#creating_a_paymenttransactionservices_payment) |

### Hosted Redirect Flow Concepts

| Term | Definition |
|------|------------|
| **Hosted Payment Page** | External page (simulated) where customer enters payment details |
| **Redirect URL** | URL returned to browser to send customer to hosted page |
| **Return URL** | URL customer returns to after payment completion |
| **State/Nonce** | Signed token preventing tampering of return parameters |

---

## 3. Architecture & Data Flow

```
┌─────────────────┐     ┌──────────────────────┐     ┌────────────────────┐
│   Storefront    │     │  PaymentTransaction  │     │  Simulated Gateway │
│   (Frontend)    │     │      Services        │     │      Module        │
└────────┬────────┘     └──────────┬───────────┘     └─────────┬──────────┘
         │                         │                           │
    1. Start Checkout              │                           │
         │────────────────────────>│                           │
         │                         │  2. Create Payment        │
         │                         │─────────────────────────->│
         │                         │                           │
         │  3. Redirect URL        │                           │
         │<────────────────────────│                           │
         │                         │                           │
    4. Redirect to Hosted Page     │                           │
         │─────────────────────────────────────────────────────>│
         │                         │                           │
         │                    SIMULATED HOSTED PAGE            │
         │                    [Success] [Fail]                 │
         │                         │                           │
    5. Return with txnId + token   │                           │
         │<─────────────────────────────────────────────────────│
         │                         │                           │
    6. Complete Checkout           │                           │
         │────────────────────────>│  7. AuthorizeAndCapture   │
         │                         │─────────────────────────->│
         │                         │  8. PaymentResponse       │
         │                         │<──────────────────────────│
         │  9. Order Confirmed     │                           │
         │<────────────────────────│                           │
```

---

## 4. Assumptions & Versions

| Item | Value | Notes |
|------|-------|-------|
| Java | 17 | As specified |
| Spring Boot | 3.x | Broadleaf MS uses Spring Boot 3 |
| Broadleaf Version | Latest MS Edition | Use Broadleaf Starter/Initializer |
| Build Tool | Maven | Assumed (safer default) |
| Storage | In-Memory (ConcurrentHashMap) | PoC simplicity; data lost on restart |

> [!WARNING]
> **multiUseToken flag investigation result**: Broadleaf uses `isSingleUsePaymentMethod` property on Payment (not "multiUseToken"). Set to `false` for reusable tokens. `PaymentRequest.createMultiUseToken` requests multi-use token creation.
> Citation: [Checkout Architecture](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/checkout-payment-architecture#creating_a_paymenttransactionservices_payment)

---

## 5. Prerequisites

1. **JDK 17+** installed
2. **Maven 3.8+** installed
3. **Docker** (for Broadleaf infrastructure services)
4. **Broadleaf Starter Project** (generated from initializer)

---

## 6. Generate Baseline Project

### Step 6.1: Access Broadleaf Initializer

> [!NOTE]
> Contact Broadleaf for access to their project initializer or use your existing starter project.

### Step 6.2: Minimum Services Required

For this PoC, you need:
- **PaymentTransactionServices** — Core payment processing
- **CartOperationServices** — Checkout workflow

### Step 6.3: Run Infrastructure

```bash
# From your project root
docker-compose up -d
```

---

## 7. Project Structure

```
broadleaf-sim-gateway-poc/
├── pom.xml
├── README.md
└── src/main/java/com/broadleafcommerce/
    ├── payment/service/gateway/
    │   ├── SimHostedGatewayType.java
    │   ├── SimHostedGatewayConfiguration.java
    │   ├── SimHostedGatewayTransactionService.java
    │   ├── SimHostedGatewayPaymentValidator.java
    │   └── SimHostedGatewayRollbackService.java
    └── vendor/simhosted/
        ├── service/
        │   ├── SimHostedConfigurationProperties.java
        │   ├── SimHostedTransactionStore.java
        │   └── SimHostedMessageConstants.java
        └── web/
            ├── SimHostedPaymentPageController.java
            └── SimHostedReturnController.java
```

---

## 8. Checkout Configuration

Add to your **CartOperationServices** `application.yml`:

```yaml
broadleaf:
  cartoperation:
    service:
      checkout:
        # Register payment method in checkout UI
        checkout-payment-method-options:
          - payment-method-type: CREDIT_CARD
            payment-method-gateway-type: SIM_HOSTED_GATEWAY
        
        # Use AUTHORIZE_AND_CAPTURE for this gateway
        checkout-transaction-types:
          SIM_HOSTED_GATEWAY: AUTHORIZE_AND_CAPTURE
        
        # Gateway priority
        payment-gateway-priorities:
          - SIM_HOSTED_GATEWAY
```

> Citation: [Checkout Configuration](https://developer.broadleafcommerce.com/services/cart-operation-services/checkout/configuration#payment_related_configuration)

---

## 9. Verification Steps

### Test 1: Hosted Checkout → AUTHORIZE_AND_CAPTURE

1. Add items to cart
2. Proceed to checkout
3. Select "Simulated Hosted Gateway" payment
4. Redirect to simulated hosted page
5. Click "Pay Now (Success)"
6. Verify return to storefront
7. Check PaymentTransaction record shows `AUTHORIZE_AND_CAPTURE` success

### Test 2: Full Refund

```bash
# Call refund endpoint (via OMS or direct API)
POST /payments/{paymentId}/refund
{
  "amount": {full_captured_amount}
}
```

### Test 3: Recurring/Off-Session Charge

```bash
# Trigger recurring charge
POST /recurring/charge-now
{
  "savedPaymentMethodId": "{id}",
  "amount": 29.99
}
```

---

## 10. Security / PCI / Logging Rules

> [!CAUTION]
> **TEST-ONLY** — This gateway simulates payment flow. Never use with real card data!

1. **No real card data** processed or stored
2. **State/nonce signing** prevents return URL tampering
3. **Never log** CVV or full card numbers (not applicable here)
4. **isSingleUsePaymentMethod=false** for recurring tokens only

---

## 11. Troubleshooting

| Issue | Solution |
|-------|----------|
| Payment option not in UI | Check `checkout-payment-method-options` in CartOps config |
| "Unknown gateway type" | Verify `gatewayType` matches exactly in all classes |
| Refund fails | Ensure original AUTHORIZE_AND_CAPTURE succeeded |
| Recurring fails | Verify `isSingleUsePaymentMethod=false` on original Payment |

---

## 12. Citations

All implementations follow official Broadleaf documentation:

1. [PaymentTransactionServices](https://developer.broadleafcommerce.com/services/payment-transaction-services)
2. [Checkout Payment Architecture](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/checkout-payment-architecture)
3. [Create a Payment Gateway Module](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module)
4. [Checkout Configuration](https://developer.broadleafcommerce.com/services/cart-operation-services/checkout/configuration)
5. [OMS Payment Interactions](https://developer.broadleafcommerce.com/services/order-operation-services/payment-interactions)
6. [Key Components](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components)
7. [Saved Payment Methods](https://developer.broadleafcommerce.com/services/payment-transaction-services/saved-payment-methods)
