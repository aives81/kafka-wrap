package com.okara.kafkaui.consumergroup;

import java.util.List;

/**
 * Modèles métier représentant un Consumer Group Kafka et ses offsets/lag.
 */
public record ConsumerGroup(
        String groupId,
        String state,
        long totalLag,
        List<MemberOffset> offsets
) {
    public record Summary(
            String groupId,
            String state
    ) {
    }

    public record MemberOffset(
            String group,
            String topic,
            int partition,
            Long currentOffset,
            Long logEndOffset,
            Long lag,
            String consumerId,
            String host,
            String clientId
    ) {
    }
}
