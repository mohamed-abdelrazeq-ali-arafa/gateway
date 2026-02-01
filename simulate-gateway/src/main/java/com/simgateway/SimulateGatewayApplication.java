package com.simgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SIMULATED PAYMENT GATEWAY - Standalone Service
 * 
 * This application mimics what a real payment provider (like Stripe, PayPal,
 * Adyen)
 * would provide. It runs as its own service and exposes:
 * 
 * 1. Hosted Payment Page - A webpage where customers enter card details
 * 2. Transaction API - REST endpoints for processing payments
 * 3. Token Storage - Stores reusable tokens for recurring payments
 * 
 * WHY SEPARATE SERVICE?
 * - In real life, Stripe/PayPal are external services you call via HTTP
 * - This simulates that separation for realistic testing and learning
 * - Broadleaf's integration code will call THIS service via HTTP
 * 
 * Runs on: http://localhost:8086
 */
@SpringBootApplication
public class SimulateGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimulateGatewayApplication.class, args);
    }
}
