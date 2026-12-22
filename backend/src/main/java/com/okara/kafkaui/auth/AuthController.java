package com.okara.kafkaui.auth;

import com.okara.kafkaui.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final TokenService tokenService;

    public AuthController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        if (!tokenService.authenticate(request.email(), request.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Email ou mot de passe incorrect."));
        }

        TokenService.IssuedToken issued = tokenService.issueToken(request.email().trim().toLowerCase());
        LoginResponse response = new LoginResponse(issued.token(), issued.email(), issued.expiresAt());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, String>>> me(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("email", authentication.getName())));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Map<String, String>>> logout() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "Déconnexion réussie.")));
    }

    public record LoginRequest(
            @NotBlank(message = "L'email est obligatoire.")
            @Email(message = "Format d'email invalide.")
            String email,

            @NotBlank(message = "Le mot de passe est obligatoire.")
            String password
    ) {
    }

    public record LoginResponse(
            String token,
            String email,
            Instant expiresAt
    ) {
    }
}
