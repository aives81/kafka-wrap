package com.okara.kafkaui.auth;

import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;

/**
 * Service léger de validation des identifiants et de génération/vérification
 * de jetons Bearer signés en HMAC-SHA256.
 */
@Service
public class TokenService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private final AuthProperties authProperties;

    public TokenService(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public boolean authenticate(String email, String password) {
        if (email == null || password == null) {
            return false;
        }
        boolean emailMatches = constantTimeEquals(
                email.trim().toLowerCase(),
                authProperties.getEmail().trim().toLowerCase()
        );
        boolean passwordMatches = constantTimeEquals(password, authProperties.getPassword());
        return emailMatches && passwordMatches;
    }

    public IssuedToken issueToken(String email) {
        Instant expiresAt = Instant.now().plus(authProperties.getTokenExpirationHours(), ChronoUnit.HOURS);
        String payload = email + "|" + expiresAt.getEpochSecond();
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return new IssuedToken(encodedPayload + "." + signature, email, expiresAt);
    }

    public Optional<String> verifyToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            return Optional.empty();
        }

        String encodedPayload = parts[0];
        String providedSignature = parts[1];
        String expectedSignature = sign(encodedPayload);
        if (!constantTimeEquals(providedSignature, expectedSignature)) {
            return Optional.empty();
        }

        try {
            String decoded = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
            int separatorIndex = decoded.lastIndexOf('|');
            if (separatorIndex <= 0) {
                return Optional.empty();
            }

            String email = decoded.substring(0, separatorIndex);
            long expiresAtEpoch = Long.parseLong(decoded.substring(separatorIndex + 1));
            if (Instant.now().getEpochSecond() > expiresAtEpoch) {
                return Optional.empty();
            }
            return Optional.of(email);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(
                    authProperties.getTokenSecret().getBytes(StandardCharsets.UTF_8),
                    HMAC_ALGORITHM
            );
            mac.init(keySpec);
            byte[] rawSignature = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(rawSignature);
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de signer le jeton d'authentification.", e);
        }
    }

    private boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }

    public record IssuedToken(String token, String email, Instant expiresAt) {
    }
}
