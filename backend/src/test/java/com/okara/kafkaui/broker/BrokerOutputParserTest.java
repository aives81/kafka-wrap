package com.okara.kafkaui.broker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BrokerOutputParserTest {

    private final BrokerOutputParser parser = new BrokerOutputParser();

    @Test
    void shouldParseBrokerApiVersions() {
        String sample = """
                kafka:9092 (id: 1 rack: null) -> (
                  Produce(0): 0 to 11 [usable: 11],
                  Fetch(1): 0 to 17 [usable: 17],
                  Metadata(3): 0 to 12 [usable: 12]
                )
                """;

        List<Broker> brokers = parser.parseBrokerApiVersions(sample);

        assertThat(brokers).hasSize(1);
        Broker broker = brokers.getFirst();
        assertThat(broker.id()).isEqualTo(1);
        assertThat(broker.host()).isEqualTo("kafka");
        assertThat(broker.port()).isEqualTo(9092);
        assertThat(broker.rack()).isNull();
        assertThat(broker.apiVersionsCount()).isEqualTo(3);
    }

    @Test
    void shouldParseQuorumStatus() {
        String sample = """
                ClusterId:              MkU3OEVBNTcwNTJENDM2Qk
                LeaderId:               1
                LeaderEpoch:            4
                HighWatermark:          152
                MaxFollowerLag:         0
                MaxFollowerLagTimeMs:   0
                CurrentVoters:          [{"id": 1, "directoryId": "abc"}]
                CurrentObservers:       []
                """;

        Broker.QuorumInfo quorum = parser.parseQuorumStatus(sample);

        assertThat(quorum.clusterId()).isEqualTo("MkU3OEVBNTcwNTJENDM2Qk");
        assertThat(quorum.leaderId()).isEqualTo(1);
        assertThat(quorum.leaderEpoch()).isEqualTo(4);
        assertThat(quorum.highWatermark()).isEqualTo(152L);
        assertThat(quorum.voters()).containsExactly(1);
        assertThat(quorum.observers()).isEmpty();
    }
}
