package com.broadleafcommerce.vendor.simhosted;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

import com.broadleafcommerce.vendor.simhosted.service.SimHostedConfigurationProperties;

/**
 * Auto-configuration for the Simulated Hosted Payment Gateway.
 * 
 * Per Broadleaf docs: "Once the necessary interfaces have been implemented and
 * their Spring beans have been registered, then you'll simply need to add the
 * module's Maven dependency to your PaymentTransactionServices project."
 * 
 * @see <a href=
 *      "https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module#integrate_your_module_into_paymenttransactionservices">Integration
 *      Docs</a>
 */
@AutoConfiguration
@EnableConfigurationProperties(SimHostedConfigurationProperties.class)
@ComponentScan(basePackages = {
        "com.broadleafcommerce.payment.service.gateway",
        "com.broadleafcommerce.vendor.simhosted"
})
public class SimHostedGatewayAutoConfiguration {
    // Auto-configuration picks up all @Service and @Controller beans via
    // ComponentScan
}
