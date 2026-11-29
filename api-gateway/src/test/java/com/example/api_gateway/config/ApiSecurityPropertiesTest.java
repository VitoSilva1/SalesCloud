package com.example.api_gateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ApiSecurityPropertiesTest {
    @Test
    void defaultsToLocalPermissiveMode() {
        assertThat(new ApiSecurityProperties(false).protectedMode()).isFalse();
        assertThat(new ApiSecurityProperties(true).protectedMode()).isTrue();
    }
}
