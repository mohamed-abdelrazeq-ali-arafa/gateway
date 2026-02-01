# Complete Guide: Broadleaf Simulated Payment Gateway

## Overview

This PoC consists of **TWO separate projects**:

| Folder | What It Is | Runs As |
|--------|------------|---------|
| `simulate-gateway/` | Fake payment gateway (like Stripe) | Standalone service on port 8086 |
| `broadleafgateway/` | Broadleaf integration code | Library added to Broadleaf |

---

## How They Work Together

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              YOUR SETUP                                  │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│   ┌─────────────────┐         HTTP          ┌──────────────────────┐   │
│   │    Broadleaf    │ ──────────────────►   │  simulate-gateway    │   │
│   │    Commerce     │                        │  (port 8086)         │   │
│   │                 │ ◄──────────────────    │                      │   │
│   │  + broadleaf-   │        JSON            │  - /api/authorize    │   │
│   │    gateway      │                        │  - /api/refund       │   │
│   │    (library)    │                        │  - /hosted/pay       │   │
│   └─────────────────┘                        └──────────────────────┘   │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Step-by-Step Instructions

### STEP 1: Start the Simulated Gateway

```bash
cd simulate-gateway
mvn spring-boot:run
```

✅ Gateway now running at **http://localhost:8086**

Test it:
```bash
curl http://localhost:8086/api/transaction/test
```

---

### STEP 2: Build the Broadleaf Integration

```bash
cd broadleafgateway
mvn clean install
```

✅ Library installed in your local Maven repository

---

### STEP 3: Add to Your Broadleaf Project

In your Broadleaf **PaymentTransactionServices** `pom.xml`, add:

```xml
<dependency>
    <groupId>com.broadleafcommerce.payment</groupId>
    <artifactId>broadleaf-simgateway-integration</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

---

### STEP 4: Configure Broadleaf Checkout

In your **CartOperationServices** `application.yml`:

```yaml
broadleaf:
  cartoperation:
    service:
      checkout:
        checkout-payment-method-options:
          - payment-method-type: CREDIT_CARD
            payment-method-gateway-type: SIM_GATEWAY
        checkout-transaction-types:
          SIM_GATEWAY: AUTHORIZE_AND_CAPTURE
        payment-gateway-priorities:
          - SIM_GATEWAY
```

---

### STEP 5: Run Everything

1. **First:** Start simulate-gateway (port 8086)
2. **Second:** Start your Broadleaf services

---

### STEP 6: Test the Flow

1. Add items to cart
2. Go to checkout
3. Select payment (will show "Simulated Gateway")
4. Complete payment
5. Check logs for transaction ID

---

## Testing Without Broadleaf

You can test the gateway directly:

### Test Payment
```bash
curl -X POST http://localhost:8086/api/authorize-and-capture \
  -H "Content-Type: application/json" \
  -d '{"amount":99.99,"currency":"USD","customerId":"test","paymentId":"p1","createReusableToken":true}'
```

### Test Refund
```bash
curl -X POST http://localhost:8086/api/refund \
  -H "Content-Type: application/json" \
  -d '{"originalTransactionId":"TXN-XXXXXXXX","amount":99.99}'
```

### Test Recurring
```bash
curl -X POST http://localhost:8086/api/charge-token \
  -H "Content-Type: application/json" \
  -d '{"tokenValue":"TOK-XXXXXXXXXXXX","amount":29.99,"paymentId":"recurring-1"}'
```

---

## Why Two Folders?

**Real World Analogy:**

| This PoC | Real World |
|----------|------------|
| `simulate-gateway/` | Stripe's servers (external) |
| `broadleafgateway/` | Stripe SDK in your code |

The gateway is **external** - you call it via HTTP.
The integration is **internal** - it's part of your Broadleaf app.

---

## Supported Operations

| Operation | Status | Description |
|-----------|--------|-------------|
| AUTHORIZE_AND_CAPTURE | ✅ | Charge customer immediately |
| FULL REFUND | ✅ | Return full amount |
| RECURRING CHARGE | ✅ | Charge using saved token |
| Partial Refund | ❌ | Not supported |
| Separate Auth/Capture | ❌ | Not supported |

---

## Documentation Citations

All Broadleaf interfaces and patterns from:
- https://developer.broadleafcommerce.com/services/payment-transaction-services
- https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module
- https://developer.broadleafcommerce.com/services/cart-operation-services/checkout/configuration
