package com.okara.kafkaui.message;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Parseur de la sortie de `kafka-console-consumer.sh` avec les propriétés
 * print.timestamp=true, print.partition=true, print.offset=true, print.key=true, key.separator=\t.
 */
@Component
public class MessageOutputParser {

    public List<KafkaMessage> parseConsumeOutput(String output) {
        List<KafkaMessage> messages = new ArrayList<>();
        if (output == null || output.isBlank()) {
            return messages;
        }

        for (String line : output.split("\\R")) {
            if (line.isBlank()) {
                continue;
            }
            if (line.startsWith("Processed a total of ")
                    || line.startsWith("Error processing message")
                    || line.startsWith("org.apache.kafka.")
                    || line.startsWith("\tat ")
                    || line.startsWith("at ")
                    || line.startsWith("Caused by:")
                    || line.startsWith("WARN ")
                    || line.startsWith("[")) {
                continue;
            }

            // Format attendu : CreateTime:1700000000000\tPartition:0\tOffset:0\t<key>\t<value>
            String[] parts = line.split("\t", 5);
            if (parts.length == 5
                    && parts[1].startsWith("Partition:")
                    && parts[2].startsWith("Offset:")) {
                Long timestamp = parseTimestamp(parts[0]);
                Integer partition = parseIntAfterColon(parts[1]);
                Long offset = parseLongAfterColon(parts[2]);
                String key = "null".equals(parts[3]) ? null : parts[3];
                String value = parts[4];
                messages.add(new KafkaMessage(partition, offset, timestamp, key, value));
            }
        }

        return messages;
    }

    private Long parseTimestamp(String token) {
        if (token == null || token.startsWith("NO_TIMESTAMP")) {
            return null;
        }
        int colon = token.indexOf(':');
        if (colon < 0 || colon == token.length() - 1) {
            return null;
        }
        try {
            return Long.parseLong(token.substring(colon + 1).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseIntAfterColon(String token) {
        int colon = token.indexOf(':');
        if (colon < 0) {
            return null;
        }
        try {
            return Integer.parseInt(token.substring(colon + 1).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long parseLongAfterColon(String token) {
        int colon = token.indexOf(':');
        if (colon < 0) {
            return null;
        }
        try {
            return Long.parseLong(token.substring(colon + 1).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
