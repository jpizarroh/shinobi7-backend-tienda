
package com.shinobi7.backendtienda.config;

import com.shinobi7.backendtienda.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void securityConfigExisteCorrectamente() {
        SecurityConfig securityConfig =
                new SecurityConfig(jwtAuthenticationFilter);

        assertNotNull(securityConfig);
    }

    @Test
    void corsConfigurationSourceSeCreaCorrectamente() {
        SecurityConfig securityConfig =
                new SecurityConfig(jwtAuthenticationFilter);

        assertNotNull(securityConfig.corsConfigurationSource());
    }
}
