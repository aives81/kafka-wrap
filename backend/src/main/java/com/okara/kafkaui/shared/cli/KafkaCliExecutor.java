package com.okara.kafkaui.shared.cli;

import com.okara.kafkaui.config.KafkaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Exécuteur centralisé et sécurisé pour les scripts CLI Apache Kafka (.sh).
 *
 * Règles de sécurité :
 * - Aucun appel à un shell (jamais de "sh -c") : tous les arguments sont passés sous forme de List<String>.
 * - Validation stricte du nom de script pour empêcher tout path traversal.
 * - Timeout configurable avec process.destroyForcibly() en cas de dépassement.
 * - Fusion stdout/stderr et restitution systématique de la commande exacte pour l'encart pédagogique.
 */
@Component
public class KafkaCliExecutor {

    private static final Logger log = LoggerFactory.getLogger(KafkaCliExecutor.class);
    private static final Pattern SAFE_SCRIPT_NAME = Pattern.compile("^[a-zA-Z0-9._-]+\\.sh$");
    private static final Pattern SAFE_UNQUOTED_ARG = Pattern.compile("^[a-zA-Z0-9._:/=@,+-]+$");

    private final KafkaConfig kafkaConfig;

    public KafkaCliExecutor(KafkaConfig kafkaConfig) {
        this.kafkaConfig = kafkaConfig;
    }

    /**
     * Exécute un script CLI Kafka en injectant automatiquement --bootstrap-server.
     */
    public CliResult execute(String scriptName, List<String> arguments) {
        return executeWithInput(scriptName, arguments, null, kafkaConfig.getCli().getTimeoutSeconds());
    }

    /**
     * Exécute un script CLI Kafka avec un timeout personnalisé.
     */
    public CliResult execute(String scriptName, List<String> arguments, long timeoutSeconds) {
        return executeWithInput(scriptName, arguments, null, timeoutSeconds);
    }

    /**
     * Exécute un script CLI Kafka avec possibilité de fournir une entrée standard (utile pour kafka-console-producer.sh).
     */
    public CliResult executeWithInput(String scriptName, List<String> arguments, String stdinInput) {
        return executeWithInput(scriptName, arguments, stdinInput, kafkaConfig.getCli().getTimeoutSeconds());
    }

    /**
     * Exécute un script CLI Kafka avec entrée standard optionnelle et timeout configurable.
     */
    public CliResult executeWithInput(String scriptName, List<String> arguments, String stdinInput, long timeoutSeconds) {
        validateScriptName(scriptName);

        List<String> fullArguments = new ArrayList<>();
        fullArguments.add("--bootstrap-server");
        fullArguments.add(kafkaConfig.getBootstrapServers());
        if (arguments != null) {
            fullArguments.addAll(arguments);
        }

        List<String> processCommand = new ArrayList<>();
        processCommand.add(resolveScriptPath(scriptName));
        processCommand.addAll(fullArguments);

        String displayCommand = formatDisplayCommand(scriptName, fullArguments);
        log.debug("Exécution CLI Kafka : {}", displayCommand);

        ProcessBuilder processBuilder = new ProcessBuilder(processCommand);
        processBuilder.redirectErrorStream(true);

        Process process = null;
        try {
            process = processBuilder.start();

            if (stdinInput != null) {
                try (Writer writer = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)) {
                    writer.write(stdinInput);
                    if (!stdinInput.endsWith("\n")) {
                        writer.write("\n");
                    }
                    writer.flush();
                }
            } else {
                process.getOutputStream().close();
            }

            Process startedProcess = process;
            CompletableFuture<String> outputFuture = CompletableFuture.supplyAsync(() -> readProcessOutput(startedProcess));

            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                String partialOutput = safeGetOutput(outputFuture);
                String timeoutMessage = "La commande a dépassé le délai maximum de " + timeoutSeconds + " secondes.";
                String combinedOutput = partialOutput.isBlank()
                        ? timeoutMessage
                        : partialOutput + System.lineSeparator() + timeoutMessage;
                throw new KafkaCliException(timeoutMessage, new CliResult(displayCommand, combinedOutput, -1), true);
            }

            int exitCode = process.exitValue();
            String output = safeGetOutput(outputFuture);
            CliResult result = new CliResult(displayCommand, output, exitCode);

            if (!result.isSuccess()) {
                log.warn("Échec commande CLI (code {}) : {}", exitCode, displayCommand);
                throw new KafkaCliException(extractErrorSummary(output, exitCode), result);
            }

            return result;
        } catch (KafkaCliException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (process != null) {
                process.destroyForcibly();
            }
            throw new KafkaCliException(
                    "Exécution de la commande interrompue.",
                    new CliResult(displayCommand, "Exécution interrompue.", -1),
                    false,
                    e
            );
        } catch (IOException e) {
            log.error("Impossible de lancer la commande CLI {} : {}", displayCommand, e.getMessage());
            throw new KafkaCliException(
                    "Impossible d'exécuter le script Kafka '" + scriptName + "' : " + e.getMessage(),
                    new CliResult(displayCommand, e.getMessage(), -1),
                    false,
                    e
            );
        }
    }

    /**
     * Formate la commande exécutée de façon lisible et copiable pour l'encart terminal pédagogique.
     */
    public String formatDisplayCommand(String scriptName, List<String> arguments) {
        StringBuilder sb = new StringBuilder(scriptName);
        for (String arg : arguments) {
            sb.append(' ').append(quoteIfNeeded(arg));
        }
        return sb.toString();
    }

    private String resolveScriptPath(String scriptName) {
        String binDir = kafkaConfig.getCli().getBinDir();
        if (binDir == null || binDir.isBlank()) {
            return scriptName;
        }
        return Path.of(binDir, scriptName).toString();
    }

    private void validateScriptName(String scriptName) {
        if (scriptName == null || !SAFE_SCRIPT_NAME.matcher(scriptName).matches()) {
            throw new IllegalArgumentException("Nom de script Kafka invalide : " + scriptName);
        }
    }

    private String quoteIfNeeded(String arg) {
        if (arg == null || arg.isEmpty()) {
            return "''";
        }
        if (SAFE_UNQUOTED_ARG.matcher(arg).matches()) {
            return arg;
        }
        return "'" + arg.replace("'", "'\"'\"'") + "'";
    }

    private String readProcessOutput(Process process) {
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!output.isEmpty()) {
                    output.append('\n');
                }
                output.append(line);
            }
        } catch (IOException e) {
            log.debug("Fin de lecture du flux de sortie du processus : {}", e.getMessage());
        }
        return output.toString().trim();
    }

    private String safeGetOutput(CompletableFuture<String> outputFuture) {
        try {
            return outputFuture.get(2, TimeUnit.SECONDS);
        } catch (Exception e) {
            return "";
        }
    }

    private String extractErrorSummary(String output, int exitCode) {
        if (output == null || output.isBlank()) {
            return "La commande Kafka a échoué avec le code de sortie " + exitCode + ".";
        }
        String[] lines = output.split("\\R");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("at ")) {
                return trimmed;
            }
        }
        return "La commande Kafka a échoué avec le code de sortie " + exitCode + ".";
    }
}
