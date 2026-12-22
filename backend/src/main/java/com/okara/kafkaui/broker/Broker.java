package com.okara.kafkaui.broker;

import java.util.List;

/**
 * Modèles métier représentant les Brokers Kafka et le Quorum KRaft.
 */
public record Broker(
        int id,
        String host,
        int port,
        String rack,
        int apiVersionsCount
) {
    public record QuorumInfo(
            String clusterId,
            Integer leaderId,
            Integer leaderEpoch,
            Long highWatermark,
            List<Integer> voters,
            List<Integer> observers
    ) {
    }
}
