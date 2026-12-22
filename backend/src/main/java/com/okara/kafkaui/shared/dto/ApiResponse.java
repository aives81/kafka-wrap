package com.okara.kafkaui.shared.dto;

import com.okara.kafkaui.shared.cli.CliResult;

/**
 * Enveloppe de réponse API standardisée garantissant la traçabilité pédagogique
 * (données structurées + commande .sh exacte + sortie brute du terminal).
 */
public record ApiResponse<T>(
        boolean success,
        T data,
        String executedCommand,
        String rawOutput,
        String error
) {
    public static <T> ApiResponse<T> ok(T data, CliResult cliResult) {
        return new ApiResponse<>(
                true,
                data,
                cliResult != null ? cliResult.command() : null,
                cliResult != null ? cliResult.output() : null,
                null
        );
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, null, null);
    }

    public static <T> ApiResponse<T> error(String errorMessage, CliResult cliResult) {
        return new ApiResponse<>(
                false,
                null,
                cliResult != null ? cliResult.command() : null,
                cliResult != null ? cliResult.output() : null,
                errorMessage
        );
    }

    public static <T> ApiResponse<T> error(String errorMessage) {
        return new ApiResponse<>(false, null, null, null, errorMessage);
    }
}
