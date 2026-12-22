package com.okara.kafkaui.topic;

import com.okara.kafkaui.shared.validation.KafkaNameValidator;

import java.util.List;
import java.util.Map;

/**
 * Modèle métier représentant un Topic Apache Kafka et ses règles de validation.
 */
public record Topic(
        String name,
        int partitionCount,
        int replicationFactor,
        boolean internal,
        Map<String, String> configs,
        List<PartitionInfo> partitions
) {

    public static String validateForCreation(String name, int partitions, int replicationFactor) {
        String validName = KafkaNameValidator.validateTopicName(name);
        if (partitions < 1) {
            throw new IllegalArgumentException("Le nombre de partitions doit être supérieur ou égal à 1.");
        }
        if (replicationFactor < 1) {
            throw new IllegalArgumentException("Le facteur de réplication doit être supérieur ou égal à 1.");
        }
        return validName;
    }

    public static String validateForPartitionAlter(String name, int partitions) {
        String validName = KafkaNameValidator.validateTopicName(name);
        if (partitions < 1) {
            throw new IllegalArgumentException("Le nombre de partitions doit être supérieur ou égal à 1.");
        }
        return validName;
    }

    public static boolean isInternalTopic(String name) {
        return name != null && name.startsWith("__");
    }

    public record PartitionInfo(
            int partition,
            int leader,
            List<Integer> replicas,
            List<Integer> isr
    ) {
    }
}
