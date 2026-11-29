package com.example.api_gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ApiSecurityProperties {
    private final boolean protectedMode;

    public ApiSecurityProperties(@Value("${app.gateway.protected:false}") boolean protectedMode) {
        this.protectedMode = protectedMode;
    }

    public boolean protectedMode() {
        return protectedMode;
    }
}
