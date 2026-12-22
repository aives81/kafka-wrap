package com.okara.kafkaui.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.auth")
public class AuthProperties {

    private String email = "kafka@admin.team";
    private String password = "password";
    private String tokenSecret = "kafka-ui-aives-default-dev-secret-change-in-prod";
    private long tokenExpirationHours = 24;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTokenSecret() {
        return tokenSecret;
    }

    public void setTokenSecret(String tokenSecret) {
        this.tokenSecret = tokenSecret;
    }

    public long getTokenExpirationHours() {
        return tokenExpirationHours;
    }

    public void setTokenExpirationHours(long tokenExpirationHours) {
        this.tokenExpirationHours = tokenExpirationHours;
    }
}
