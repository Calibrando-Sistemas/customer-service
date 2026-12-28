package com.gage.customer.service.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        Secret secret
) {
    public record Secret(String key) {}

}
