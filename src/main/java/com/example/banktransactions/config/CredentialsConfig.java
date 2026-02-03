package com.example.banktransactions.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.credentials")
@Data
public class CredentialsConfig {
    private String username;
    private String password;
}
