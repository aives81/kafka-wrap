package com.okara.kafkaui.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        AuthProperties properties = new AuthProperties();
        properties.setEmail("kafka@admin.team");
        properties.setPassword("password");
        properties.setTokenSecret("test-secret-key");
        properties.setTokenExpirationHours(2);
        tokenService = new TokenService(properties);
    }

    @Test
    void authenticatesDefaultCredentials() {
        assertThat(tokenService.authenticate("kafka@admin.team", "password")).isTrue();
        assertThat(tokenService.authenticate("KAFKA@ADMIN.TEAM", "password")).isTrue();
        assertThat(tokenService.authenticate("kafka@admin.team", "wrong")).isFalse();
        assertThat(tokenService.authenticate("other@okara.team", "password")).isFalse();
    }

    @Test
    void issuesAndVerifiesSignedToken() {
        TokenService.IssuedToken issued = tokenService.issueToken("kafka@admin.team");

        assertThat(tokenService.verifyToken(issued.token())).contains("kafka@admin.team");
        assertThat(tokenService.verifyToken(issued.token() + "tampered")).isEmpty();
        assertThat(tokenService.verifyToken("invalid-token")).isEmpty();
    }
}
