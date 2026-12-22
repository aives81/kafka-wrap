package com.okara.kafkaui.shared.cli;

/**
 * Exception levée lorsqu'une commande CLI Kafka échoue ou dépasse son timeout.
 * Conserve le CliResult afin de toujours restituer la commande exacte et la sortie brute à l'utilisateur.
 */
public class KafkaCliException extends RuntimeException {

    private final CliResult cliResult;
    private final boolean timedOut;

    public KafkaCliException(String message, CliResult cliResult) {
        this(message, cliResult, false, null);
    }

    public KafkaCliException(String message, CliResult cliResult, boolean timedOut) {
        this(message, cliResult, timedOut, null);
    }

    public KafkaCliException(String message, CliResult cliResult, boolean timedOut, Throwable cause) {
        super(message, cause);
        this.cliResult = cliResult;
        this.timedOut = timedOut;
    }

    public CliResult getCliResult() {
        return cliResult;
    }

    public boolean isTimedOut() {
        return timedOut;
    }
}
