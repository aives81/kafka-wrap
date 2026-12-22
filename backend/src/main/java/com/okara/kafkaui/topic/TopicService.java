package com.okara.kafkaui.topic;

import com.okara.kafkaui.shared.cli.CliResult;
import com.okara.kafkaui.shared.cli.KafkaCliException;
import com.okara.kafkaui.shared.cli.KafkaCliExecutor;
import com.okara.kafkaui.shared.dto.ApiResponse;
import com.okara.kafkaui.shared.validation.KafkaNameValidator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service CRUD pour les Topics Kafka via le script officiel `kafka-topics.sh`.
 */
@Service
public class TopicService {

    private static final String KAFKA_TOPICS_SCRIPT = "kafka-topics.sh";

    private final KafkaCliExecutor cliExecutor;
    private final TopicOutputParser outputParser;

    public TopicService(KafkaCliExecutor cliExecutor, TopicOutputParser outputParser) {
        this.cliExecutor = cliExecutor;
        this.outputParser = outputParser;
    }

    public ApiResponse<List<Topic>> listTopics(boolean includeInternal) {
        List<String> args = new ArrayList<>();
        args.add("--describe");
        if (!includeInternal) {
            args.add("--exclude-internal");
        }

        CliResult result = cliExecutor.execute(KAFKA_TOPICS_SCRIPT, args);
        List<Topic> topics = outputParser.parseDescribeOutput(result.output());
        return ApiResponse.ok(topics, result);
    }

    public ApiResponse<Topic> describeTopic(String topicName) {
        String validName = KafkaNameValidator.validateTopicName(topicName);
        CliResult result = cliExecutor.execute(KAFKA_TOPICS_SCRIPT, List.of("--describe", "--topic", validName));
        List<Topic> topics = outputParser.parseDescribeOutput(result.output());

        Topic topic = topics.stream()
                .filter(t -> t.name().equals(validName))
                .findFirst()
                .orElseThrow(() -> new KafkaCliException(
                        "Topic '" + validName + "' does not exist.",
                        new CliResult(result.command(), result.output(), 1)
                ));

        return ApiResponse.ok(topic, result);
    }

    public ApiResponse<Topic> createTopic(String name, int partitions, int replicationFactor) {
        String validName = Topic.validateForCreation(name, partitions, replicationFactor);

        List<String> args = List.of(
                "--create",
                "--topic", validName,
                "--partitions", String.valueOf(partitions),
                "--replication-factor", String.valueOf(replicationFactor)
        );
        CliResult result = cliExecutor.execute(KAFKA_TOPICS_SCRIPT, args);

        Topic created = new Topic(
                validName,
                partitions,
                replicationFactor,
                Topic.isInternalTopic(validName),
                Map.of(),
                List.of()
        );
        return ApiResponse.ok(created, result);
    }

    public ApiResponse<Map<String, Object>> updatePartitions(String topicName, int partitions) {
        String validName = Topic.validateForPartitionAlter(topicName, partitions);

        List<String> args = List.of(
                "--alter",
                "--topic", validName,
                "--partitions", String.valueOf(partitions)
        );
        CliResult result = cliExecutor.execute(KAFKA_TOPICS_SCRIPT, args);

        return ApiResponse.ok(
                Map.of(
                        "name", validName,
                        "partitionCount", partitions,
                        "message", "Nombre de partitions mis à jour."
                ),
                result
        );
    }

    public ApiResponse<Map<String, String>> deleteTopic(String topicName) {
        String validName = KafkaNameValidator.validateTopicName(topicName);

        CliResult result = cliExecutor.execute(KAFKA_TOPICS_SCRIPT, List.of("--delete", "--topic", validName));
        return ApiResponse.ok(
                Map.of(
                        "name", validName,
                        "message", "Topic supprimé avec succès."
                ),
                result
        );
    }
}
