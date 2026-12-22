package com.okara.kafkaui.topic;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parseur de la sortie texte de `kafka-topics.sh --describe` (compatible Apache Kafka 3.x / KRaft).
 */
@Component
public class TopicOutputParser {

    private static final Pattern SUMMARY_PATTERN = Pattern.compile(
            "Topic:\\s*(\\S+).*?PartitionCount:\\s*(\\d+).*?ReplicationFactor:\\s*(\\d+)(?:.*?Configs:\\s*(.*))?"
    );

    private static final Pattern PARTITION_PATTERN = Pattern.compile(
            "Topic:\\s*(\\S+)\\s+Partition:\\s*(\\d+)\\s+Leader:\\s*(\\S+)\\s+Replicas:\\s*([\\d,]*)\\s+Isr:\\s*([\\d,]*)"
    );

    public List<Topic> parseDescribeOutput(String rawOutput) {
        if (rawOutput == null || rawOutput.isBlank()) {
            return List.of();
        }

        Map<String, TopicBuilder> builders = new LinkedHashMap<>();

        for (String rawLine : rawOutput.split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            Matcher partitionMatcher = PARTITION_PATTERN.matcher(line);
            if (partitionMatcher.find()) {
                String topicName = partitionMatcher.group(1);
                int partition = Integer.parseInt(partitionMatcher.group(2));
                int leader = parseLeader(partitionMatcher.group(3));
                List<Integer> replicas = parseIntList(partitionMatcher.group(4));
                List<Integer> isr = parseIntList(partitionMatcher.group(5));

                TopicBuilder builder = builders.computeIfAbsent(topicName, TopicBuilder::new);
                builder.partitions.add(new Topic.PartitionInfo(partition, leader, replicas, isr));
                continue;
            }

            Matcher summaryMatcher = SUMMARY_PATTERN.matcher(line);
            if (summaryMatcher.find()) {
                String topicName = summaryMatcher.group(1);
                int partitionCount = Integer.parseInt(summaryMatcher.group(2));
                int replicationFactor = Integer.parseInt(summaryMatcher.group(3));
                Map<String, String> configs = parseConfigs(summaryMatcher.group(4));

                TopicBuilder builder = builders.computeIfAbsent(topicName, TopicBuilder::new);
                builder.partitionCount = partitionCount;
                builder.replicationFactor = replicationFactor;
                builder.configs = configs;
            }
        }

        return builders.values().stream()
                .map(TopicBuilder::build)
                .toList();
    }

    private int parseLeader(String value) {
        if (value == null || value.isBlank() || "none".equalsIgnoreCase(value)) {
            return -1;
        }
        return Integer.parseInt(value);
    }

    private List<Integer> parseIntList(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .toList();
    }

    private Map<String, String> parseConfigs(String rawConfigs) {
        if (rawConfigs == null || rawConfigs.isBlank()) {
            return Collections.emptyMap();
        }
        Map<String, String> configs = new LinkedHashMap<>();
        for (String entry : rawConfigs.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            int eqIndex = trimmed.indexOf('=');
            if (eqIndex > 0) {
                configs.put(trimmed.substring(0, eqIndex).trim(), trimmed.substring(eqIndex + 1).trim());
            }
        }
        return configs;
    }

    private static class TopicBuilder {
        private final String name;
        private int partitionCount;
        private int replicationFactor;
        private Map<String, String> configs = Collections.emptyMap();
        private final List<Topic.PartitionInfo> partitions = new ArrayList<>();

        private TopicBuilder(String name) {
            this.name = name;
        }

        private Topic build() {
            int effectivePartitionCount = partitionCount > 0 ? partitionCount : partitions.size();
            return new Topic(
                    name,
                    effectivePartitionCount,
                    replicationFactor,
                    Topic.isInternalTopic(name),
                    Map.copyOf(configs),
                    List.copyOf(partitions)
            );
        }
    }
}
