package com.okara.kafkaui.config;

import com.okara.kafkaui.shared.cli.KafkaCliException;
import com.okara.kafkaui.shared.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Gestionnaire global d'exceptions API.
 * Garantit que même en cas d'erreur CLI Kafka, la commande exécutée et la sortie brute sont renvoyées.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(KafkaCliException.class)
    public ResponseEntity<ApiResponse<Void>> handleKafkaCliException(KafkaCliException ex) {
        HttpStatus status = resolveCliErrorStatus(ex);
        return ResponseEntity.status(status)
                .body(ApiResponse.error(ex.getMessage(), ex.getCliResult()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationErrors(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(" "));
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(message.isBlank() ? "Données de requête invalides." : message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception ex) {
        log.error("Erreur serveur inattendue", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Une erreur interne est survenue."));
    }

    private HttpStatus resolveCliErrorStatus(KafkaCliException ex) {
        if (ex.isTimedOut()) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        String output = ex.getCliResult() != null && ex.getCliResult().output() != null
                ? ex.getCliResult().output().toLowerCase()
                : "";
        if (output.contains("already exists")) {
            return HttpStatus.CONFLICT;
        }
        if (output.contains("does not exist")) {
            return HttpStatus.NOT_FOUND;
        }
        if (output.contains("invalid") || output.contains("cannot be decreased") || output.contains("replication factor")) {
            return HttpStatus.BAD_REQUEST;
        }
        return HttpStatus.BAD_GATEWAY;
    }
}
