package com.okara.kafkaui.consumergroup;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Parseur des sorties CLI de `kafka-consumer-groups.sh`.
 */
@Component
public class ConsumerGroupOutputParser {

    public List<ConsumerGroup.Summary> parseListOutput(String output) {
        List<ConsumerGroup.Summary> groups = new ArrayList<>();
        if (output == null || output.isBlank()) {
            return groups;
        }

        for (String rawLine : output.split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("GROUP")) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length >= 2) {
                groups.add(new ConsumerGroup.Summary(parts[0], parts[1]));
            } else if (parts.length == 1) {
                groups.add(new ConsumerGroup.Summary(parts[0], "UNKNOWN"));
            }
        }
        return groups;
    }

    public ConsumerGroup parseDescribeOutput(String groupId, String output) {
        List<ConsumerGroup.MemberOffset> offsets = new ArrayList<>();
        String state = "UNKNOWN";
        long totalLag = 0L;

        if (output == null || output.isBlank()) {
            return new ConsumerGroup(groupId, state, 0L, offsets);
        }

        for (String rawLine : output.split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("Consumer group '") && line.contains("has no active members")) {
                state = "EMPTY";
                continue;
            }
            if (line.startsWith("GROUP ") || line.startsWith("GROUP\t")) {
                continue;
            }

            String[] parts = line.split("\\s+");
            if (parts.length >= 6 && parts[0].equals(groupId)) {
                String topic = parts[1];
                Integer partition = parseIntSafe(parts[2]);
                if (partition == null) {
                    continue;
                }
                Long currentOffset = parseLongSafe(parts[3]);
                Long logEndOffset = parseLongSafe(parts[4]);
                Long lag = parseLongSafe(parts[5]);
                String consumerId = parts.length > 6 && !"-".equals(parts[6]) ? parts[6] : null;
                String host = parts.length > 7 && !"-".equals(parts[7]) ? parts[7] : null;
                String clientId = parts.length > 8 && !"-".equals(parts[8]) ? parts[8] : null;

                if (lag != null && lag > 0) {
                    totalLag += lag;
                }
                if (consumerId != null && "UNKNOWN".equals(state)) {
                    state = "STABLE";
                }

                offsets.add(new ConsumerGroup.MemberOffset(
                        parts[0], topic, partition, currentOffset, logEndOffset, lag, consumerId, host, clientId
                ));
            }
        }

        return new ConsumerGroup(groupId, state, totalLag, offsets);
    }

    private Integer parseIntSafe(String val) {
        if (val == null || "-".equals(val)) {
            return null;
        }
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long parseLongSafe(String val) {
        if (val == null || "-".equals(val)) {
            return null;
        }
        try {
            return Long.parseLong(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
