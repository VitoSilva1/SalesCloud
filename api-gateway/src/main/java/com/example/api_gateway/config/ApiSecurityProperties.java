package com.example.api_gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ApiSecurityProperties {
    private final boolean protectedMode;

    public ApiSecurityProperties(@Value("${GATEWAY_PROTECTED:false}") boolean protectedMode) {
        this.protectedMode = protectedMode;
    }

    public boolean protectedMode() {
        return protectedMode;
    }
}
