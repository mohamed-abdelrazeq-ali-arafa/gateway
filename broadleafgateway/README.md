# Broadleaf Gateway Integration

This module connects **Broadleaf Commerce** to our **simulate-gateway** service.

## What This Is

This is a **library/module** (not a standalone app) that:
- Implements Broadleaf's payment gateway interfaces
- Makes HTTP calls to the simulate-gateway service
- Gets added as a dependency to your Broadleaf project

## How To Use

### Step 1: Build This Module
```bash
cd broadleafgateway
mvn clean install
```

### Step 2: Add To Your Broadleaf PaymentTransactionServices
In your Broadleaf project's `pom.xml`:
```xml
<dependency>
    <groupId>com.broadleafcommerce.payment</groupId>
    <artifactId>broadleaf-simgateway-integration</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### Step 3: Configure CartOperationServices
In your CartOperationServices `application.yml`:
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

## Broadleaf Interfaces Implemented

| Class | Interface | Purpose |
|-------|-----------|---------|
| `SimGatewayType` | `PaymentGatewayType` | Gateway identifier |
| `SimGatewayConfiguration` | `PaymentGatewayConfiguration` | Supported operations |
| `SimGatewayTransactionService` | `PaymentGatewayTransactionService` | Execute transactions |
| `SimGatewayPaymentValidator` | `PaymentGatewayPaymentValidator` | Validate payments |
| `SimGatewayRollbackService` | `PaymentGatewayRollbackService` | Rollback on failure |

## Project Structure

```
broadleafgateway/
├── pom.xml
└── src/main/java/com/broadleafcommerce/payment/gateway/
    ├── SimGatewayType.java              # Gateway type ID
    ├── SimGatewayConfiguration.java      # What operations we support
    ├── SimGatewayTransactionService.java # HTTP calls to gateway
    ├── SimGatewayPaymentValidator.java   # Validation
    ├── SimGatewayRollbackService.java    # Rollback handling
    └── SimGatewayAutoConfiguration.java  # Spring auto-config
```
