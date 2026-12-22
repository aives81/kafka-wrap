package com.okara.kafkaui.shared.cli;

import com.okara.kafkaui.config.KafkaConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KafkaCliExecutorTest {

    @Test
    void formatDisplayCommandQuotesOnlySpecialArguments() {
        KafkaConfig config = new KafkaConfig();
        KafkaCliExecutor executor = new KafkaCliExecutor(config);

        String formatted = executor.formatDisplayCommand(
                "kafka-topics.sh",
                List.of("--bootstrap-server", "kafka:9092", "--create", "--topic", "orders", "--note", "hello world")
        );

        assertThat(formatted)
                .isEqualTo("kafka-topics.sh --bootstrap-server kafka:9092 --create --topic orders --note 'hello world'");
    }

    @Test
    void rejectsInvalidScriptNamesToPreventPathTraversal() {
        KafkaConfig config = new KafkaConfig();
        KafkaCliExecutor executor = new KafkaCliExecutor(config);

        assertThatThrownBy(() -> executor.execute("../evil.sh", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> executor.execute("kafka-topics.sh; rm -rf /", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void executesScriptAndCapturesStdoutAndDisplayCommand(@TempDir Path tempDir) throws Exception {
        Path script = tempDir.resolve("mock-kafka.sh");
        Files.writeString(script, "#!/bin/sh\necho \"ARGS:$*\"\n");
        Files.setPosixFilePermissions(script, PosixFilePermissions.fromString("rwxr-xr-x"));

        KafkaConfig config = new KafkaConfig();
        config.setBootstrapServers("kafka:9092");
        config.getCli().setBinDir(tempDir.toString());
        KafkaCliExecutor executor = new KafkaCliExecutor(config);

        CliResult result = executor.execute("mock-kafka.sh", List.of("--list"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.command()).isEqualTo("mock-kafka.sh --bootstrap-server kafka:9092 --list");
        assertThat(result.output()).isEqualTo("ARGS:--bootstrap-server kafka:9092 --list");
    }

    @Test
    void throwsKafkaCliExceptionWithCommandAndOutputOnNonZeroExit(@TempDir Path tempDir) throws Exception {
        Path script = tempDir.resolve("fail-kafka.sh");
        Files.writeString(script, "#!/bin/sh\necho \"Topic 'orders' already exists.\" >&2\nexit 1\n");
        Files.setPosixFilePermissions(script, PosixFilePermissions.fromString("rwxr-xr-x"));

        KafkaConfig config = new KafkaConfig();
        config.setBootstrapServers("kafka:9092");
        config.getCli().setBinDir(tempDir.toString());
        KafkaCliExecutor executor = new KafkaCliExecutor(config);

        assertThatThrownBy(() -> executor.execute("fail-kafka.sh", List.of("--create", "--topic", "orders")))
                .isInstanceOf(KafkaCliException.class)
                .satisfies(ex -> {
                    KafkaCliException cliEx = (KafkaCliException) ex;
                    assertThat(cliEx.isTimedOut()).isFalse();
                    assertThat(cliEx.getCliResult().exitCode()).isEqualTo(1);
                    assertThat(cliEx.getCliResult().command())
                            .isEqualTo("fail-kafka.sh --bootstrap-server kafka:9092 --create --topic orders");
                    assertThat(cliEx.getCliResult().output()).contains("already exists");
                });
    }
}
