# Simulated Payment Gateway

A **standalone** payment gateway service that mimics what real gateways like Stripe or PayPal provide.

## What This Is

This is a **separate service** that runs on port 8086. It simulates:
- Hosted payment page (customer enters card details)
- Transaction API (authorize, capture, refund)
- Token storage (for recurring payments)

## How To Run

```bash
cd simulate-gateway
mvn spring-boot:run
```

The gateway will start at: **http://localhost:8086**

## API Endpoints

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/api/authorize-and-capture` | POST | Charge customer |
| `/api/refund` | POST | Refund a payment |
| `/api/charge-token` | POST | Charge with saved token |
| `/api/transaction/{id}` | GET | Get transaction details |
| `/hosted/pay` | GET | Hosted payment page |

## Test The Gateway Directly

### 1. Charge a Customer
```bash
curl -X POST http://localhost:8086/api/authorize-and-capture \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 99.99,
    "currency": "USD",
    "customerId": "cust-123",
    "paymentId": "pay-456",
    "createReusableToken": true
  }'
```

### 2. Refund
```bash
curl -X POST http://localhost:8086/api/refund \
  -H "Content-Type: application/json" \
  -d '{
    "originalTransactionId": "TXN-XXXXXXXX",
    "amount": 99.99
  }'
```

### 3. Recurring Charge
```bash
curl -X POST http://localhost:8086/api/charge-token \
  -H "Content-Type: application/json" \
  -d '{
    "tokenValue": "TOK-XXXXXXXXXXXX",
    "amount": 29.99,
    "paymentId": "recurring-001"
  }'
```

### 4. View Hosted Page
Open browser: `http://localhost:8086/hosted/pay?amount=50&paymentId=test&returnUrl=http://localhost:3000/done`

## Project Structure

```
simulate-gateway/
├── pom.xml
├── src/main/java/com/simgateway/
│   ├── SimulateGatewayApplication.java   # Main app
│   ├── controller/
│   │   ├── TransactionController.java    # REST API
│   │   └── HostedPaymentController.java  # Hosted page
│   ├── model/
│   │   ├── Transaction.java              # Transaction record
│   │   └── ReusableToken.java            # Saved token
│   └── service/
│       └── TransactionStore.java         # In-memory storage
└── src/main/resources/
    ├── application.yml
    └── templates/payment-page.html       # Hosted page UI
```
