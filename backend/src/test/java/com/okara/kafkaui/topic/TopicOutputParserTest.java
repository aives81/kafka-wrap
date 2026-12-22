package com.okara.kafkaui.topic;

import com.okara.kafkaui.shared.validation.KafkaNameValidator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TopicOutputParserTest {

    private final TopicOutputParser parser = new TopicOutputParser();

    @Test
    void parsesKafka39DescribeOutput() {
        String output = """
                Topic: orders\tTopicId: abc123XYZ\tPartitionCount: 2\tReplicationFactor: 1\tConfigs: segment.bytes=1073741824,retention.ms=604800000
                \tTopic: orders\tPartition: 0\tLeader: 1\tReplicas: 1\tIsr: 1\tElr: \tLastKnownElr:\s
                \tTopic: orders\tPartition: 1\tLeader: none\tReplicas: 1,2\tIsr: 1\tElr: \tLastKnownElr:\s
                Topic: __consumer_offsets\tTopicId: def456\tPartitionCount: 1\tReplicationFactor: 1\tConfigs:\s
                \tTopic: __consumer_offsets\tPartition: 0\tLeader: 1\tReplicas: 1\tIsr: 1
                """;

        List<Topic> topics = parser.parseDescribeOutput(output);

        assertThat(topics).hasSize(2);

        Topic orders = topics.get(0);
        assertThat(orders.name()).isEqualTo("orders");
        assertThat(orders.partitionCount()).isEqualTo(2);
        assertThat(orders.replicationFactor()).isEqualTo(1);
        assertThat(orders.internal()).isFalse();
        assertThat(orders.configs()).containsEntry("retention.ms", "604800000");
        assertThat(orders.partitions()).hasSize(2);
        assertThat(orders.partitions().get(1).leader()).isEqualTo(-1);
        assertThat(orders.partitions().get(1).replicas()).containsExactly(1, 2);

        Topic internal = topics.get(1);
        assertThat(internal.name()).isEqualTo("__consumer_offsets");
        assertThat(internal.internal()).isTrue();
    }

    @Test
    void returnsEmptyListOnBlankOutput() {
        assertThat(parser.parseDescribeOutput("")).isEmpty();
        assertThat(parser.parseDescribeOutput("   \n  ")).isEmpty();
    }

    @Test
    void validatesTopicNamesStrictly() {
        assertThat(KafkaNameValidator.validateTopicName("orders.v1_prod-eu")).isEqualTo("orders.v1_prod-eu");

        assertThatThrownBy(() -> KafkaNameValidator.validateTopicName("--delete"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> KafkaNameValidator.validateTopicName("orders; rm -rf /"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> KafkaNameValidator.validateTopicName(".."))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
