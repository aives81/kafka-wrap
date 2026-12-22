package com.okara.kafkaui.message;

/**
 * Modèle métier représentant un message Kafka consommé ou produit.
 */
public record KafkaMessage(
        Integer partition,
        Long offset,
        Long timestamp,
        String key,
        String value
) {
}
