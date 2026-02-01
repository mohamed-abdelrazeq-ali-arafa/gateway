package com.broadleafcommerce.payment.gateway;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * AUTO-CONFIGURATION - Registers all beans automatically.
 * 
 * WHY THIS CLASS?
 * - Spring Boot auto-detects this and loads our gateway beans
 * - No manual configuration needed in Broadleaf's code
 * - Just add the dependency and it works
 */
@AutoConfiguration
@ComponentScan(basePackages = "com.broadleafcommerce.payment.gateway")
public class SimGatewayAutoConfiguration {
}
