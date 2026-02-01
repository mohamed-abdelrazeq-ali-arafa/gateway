package com.broadleafcommerce.vendor.simhosted.web;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import com.broadleafcommerce.vendor.simhosted.service.SimHostedConfigurationProperties;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedMessageConstants;

/**
 * Controller serving the simulated hosted payment page.
 * 
 * This simulates an external hosted payment page that the customer is
 * redirected to.
 * In a real gateway, this page would be hosted by the PSP.
 */
@Controller
@RequestMapping("/sim-hosted")
public class SimHostedPaymentPageController {

    private final SimHostedConfigurationProperties properties;

    public SimHostedPaymentPageController(SimHostedConfigurationProperties properties) {
        this.properties = properties;
    }

    /**
     * Display the simulated hosted payment page.
     * Customer arrives here after redirect from Broadleaf checkout.
     */
    @GetMapping("/pay")
    public String showPaymentPage(
            @RequestParam String state,
            @RequestParam String amount,
            @RequestParam(required = false, defaultValue = "USD") String currency,
            @RequestParam String returnUrl,
            @RequestParam(required = false) String cancelUrl,
            Model model) {

        model.addAttribute("state", state);
        model.addAttribute("amount", amount);
        model.addAttribute("currency", currency);
        model.addAttribute("returnUrl", returnUrl);
        model.addAttribute("cancelUrl", cancelUrl != null ? cancelUrl : returnUrl);

        return "sim-hosted-payment";
    }

    /**
     * Process payment form submission.
     * Generates simulated transaction ID and redirects back to Broadleaf.
     */
    @PostMapping("/process")
    public RedirectView processPayment(
            @RequestParam String state,
            @RequestParam String amount,
            @RequestParam String returnUrl,
            @RequestParam String action) {

        if ("cancel".equals(action)) {
            // User cancelled - redirect with failure status
            String redirectUrl = returnUrl +
                    "?status=CANCELLED" +
                    "&state=" + state +
                    "&sig="
                    + generateSignature(state, "CANCELLED", properties.forTenant(null, null).getSigningSecret());
            return new RedirectView(redirectUrl);
        }

        // Generate simulated transaction ID and reusable token
        String txnId = "SIM-" + System.currentTimeMillis();
        String reusableToken = "TOK-" + System.currentTimeMillis();

        // Build return URL with success parameters
        String signature = generateSignature(state, txnId, properties.forTenant(null, null).getSigningSecret());
        String redirectUrl = returnUrl +
                "?" + SimHostedMessageConstants.STATUS_PARAM + "=SUCCESS" +
                "&" + SimHostedMessageConstants.STATE_PARAM + "=" + state +
                "&" + SimHostedMessageConstants.TXN_ID_PARAM + "=" + txnId +
                "&" + SimHostedMessageConstants.TOKEN_PARAM + "=" + reusableToken +
                "&" + SimHostedMessageConstants.SIGNATURE_PARAM + "=" + signature;

        return new RedirectView(redirectUrl);
    }

    /**
     * Generate HMAC-like signature for verifying return parameters.
     * Uses simple SHA-256 hash for PoC (real implementation should use HMAC).
     */
    private String generateSignature(String state, String value, String secret) {
        try {
            String data = state + "|" + value + "|" + secret;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash).substring(0, 16);
        } catch (Exception e) {
            return "INVALID";
        }
    }
}
