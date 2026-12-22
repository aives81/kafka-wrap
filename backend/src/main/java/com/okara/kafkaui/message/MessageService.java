package com.okara.kafkaui.message;

import com.okara.kafkaui.shared.cli.CliResult;
import com.okara.kafkaui.shared.cli.KafkaCliException;
import com.okara.kafkaui.shared.cli.KafkaCliExecutor;
import com.okara.kafkaui.shared.dto.ApiResponse;
import com.okara.kafkaui.shared.validation.KafkaNameValidator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service Produce & Consume via `kafka-console-producer.sh` et `kafka-console-consumer.sh`.
 */
@Service
public class MessageService {

    private static final String PRODUCER_SCRIPT = "kafka-console-producer.sh";
    private static final String CONSUMER_SCRIPT = "kafka-console-consumer.sh";
    private static final int DEFAULT_MAX_MESSAGES = 20;
    private static final int MAX_ALLOWED_MESSAGES = 200;
    private static final int CONSUMER_TIMEOUT_MS = 3000;

    private final KafkaCliExecutor cliExecutor;
    private final MessageOutputParser outputParser;

    public MessageService(KafkaCliExecutor cliExecutor, MessageOutputParser outputParser) {
        this.cliExecutor = cliExecutor;
        this.outputParser = outputParser;
    }

    public ApiResponse<Map<String, Object>> produce(String topicName, String key, String value) {
        String validTopic = KafkaNameValidator.validateTopicName(topicName);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Le contenu du message est obligatoire.");
        }

        // kafka-console-producer.sh découpe les messages sur les sauts de ligne
        String sanitizedValue = value.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ');
        List<String> args = new ArrayList<>();
        args.add("--topic");
        args.add(validTopic);

        String stdinPayload;
        String cleanKey = (key != null && !key.isBlank())
                ? key.trim().replace("\r\n", "").replace('\n', ' ').replace('\t', ' ')
                : null;

        if (cleanKey != null) {
            args.add("--property");
            args.add("parse.key=true");
            args.add("--property");
            args.add("key.separator=\t");
            stdinPayload = cleanKey + "\t" + sanitizedValue;
        } else {
            stdinPayload = sanitizedValue;
        }

        CliResult result = cliExecutor.executeWithInput(PRODUCER_SCRIPT, args, stdinPayload);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("topic", validTopic);
        payload.put("key", cleanKey);
        payload.put("value", sanitizedValue);
        payload.put("message", "Message publié avec succès.");
        return ApiResponse.ok(payload, result);
    }

    public ApiResponse<List<KafkaMessage>> consume(String topicName, boolean fromBeginning, Integer maxMessages) {
        String validTopic = KafkaNameValidator.validateTopicName(topicName);
        int limit = (maxMessages == null || maxMessages < 1)
                ? DEFAULT_MAX_MESSAGES
                : Math.min(maxMessages, MAX_ALLOWED_MESSAGES);

        List<String> args = new ArrayList<>();
        args.add("--topic");
        args.add(validTopic);
        if (fromBeginning) {
            args.add("--from-beginning");
        }
        args.add("--max-messages");
        args.add(String.valueOf(limit));
        args.add("--timeout-ms");
        args.add(String.valueOf(CONSUMER_TIMEOUT_MS));
        args.add("--property");
        args.add("print.timestamp=true");
        args.add("--property");
        args.add("print.partition=true");
        args.add("--property");
        args.add("print.offset=true");
        args.add("--property");
        args.add("print.key=true");
        args.add("--property");
        args.add("key.separator=\t");
        args.add("--property");
        args.add("null.literal=null");

        try {
            CliResult result = cliExecutor.execute(CONSUMER_SCRIPT, args);
            List<KafkaMessage> messages = outputParser.parseConsumeOutput(result.output());
            return ApiResponse.ok(messages, result);
        } catch (KafkaCliException ex) {
            // Comportement normal de kafka-console-consumer.sh --timeout-ms lorsque le topic
            // contient moins de messages que maxMessages (exit code 1 + TimeoutException).
            String rawOutput = ex.getCliResult() != null && ex.getCliResult().output() != null
                    ? ex.getCliResult().output()
                    : "";
            if (!ex.isTimedOut()
                    && rawOutput.contains("TimeoutException")
                    && !rawOutput.contains("UnknownTopicOrPartitionException")) {
                List<KafkaMessage> messages = outputParser.parseConsumeOutput(rawOutput);
                return ApiResponse.ok(messages, ex.getCliResult());
            }
            throw ex;
        }
    }
}
