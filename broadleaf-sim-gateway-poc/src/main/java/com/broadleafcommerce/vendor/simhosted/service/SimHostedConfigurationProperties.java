package com.broadleafcommerce.vendor.simhosted.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import com.broadleafcommerce.paymentgateway.properties.DiscriminatedProperties;

/**
 * Configuration properties for the Simulated Hosted Gateway.
 * 
 * Per Broadleaf docs: "To allow for differing values per tenant or application,
 * we have our @ConfigurationProperties-annotated class extend
 * DiscriminatedProperties."
 * 
 * @see <a href=
 *      "https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module#configuring_your_integration">Configuration
 *      Docs</a>
 */
@ConfigurationProperties(prefix = "broadleaf.sim-hosted-gateway")
public class SimHostedConfigurationProperties
        extends DiscriminatedProperties<SimHostedConfigurationProperties.GatewayProperties> {

    public static class GatewayProperties {

        /**
         * Base URL where the simulated hosted payment page is served.
         * Default: http://localhost:8086
         */
        private String hostedPageBaseUrl = "http://localhost:8086";

        /**
         * Secret key for signing state/nonce parameters (prevents tampering).
         * TEST-ONLY: In production, use secure key management.
         */
        private String signingSecret = "sim-hosted-secret-key-change-me";

        /**
         * Whether to enable this gateway.
         */
        private boolean enabled = true;

        public String getHostedPageBaseUrl() {
            return hostedPageBaseUrl;
        }

        public void setHostedPageBaseUrl(String hostedPageBaseUrl) {
            this.hostedPageBaseUrl = hostedPageBaseUrl;
        }

        public String getSigningSecret() {
            return signingSecret;
        }

        public void setSigningSecret(String signingSecret) {
            this.signingSecret = signingSecret;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
