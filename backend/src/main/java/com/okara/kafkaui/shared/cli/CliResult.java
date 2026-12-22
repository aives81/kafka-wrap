package com.okara.kafkaui.shared.cli;

/**
 * Résultat brut de l'exécution d'une commande CLI Apache Kafka.
 */
public record CliResult(
        String command,
        String output,
        int exitCode
) {
    public boolean isSuccess() {
        return exitCode == 0;
    }
}
