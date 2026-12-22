package com.okara.kafkaui.consumergroup;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConsumerGroupOutputParserTest {

    private final ConsumerGroupOutputParser parser = new ConsumerGroupOutputParser();

    @Test
    void shouldParseListWithState() {
        String sample = """
                GROUP             STATE
                orders-consumer   Stable
                billing-group     Empty
                """;

        List<ConsumerGroup.Summary> groups = parser.parseListOutput(sample);

        assertThat(groups).hasSize(2);
        assertThat(groups.get(0).groupId()).isEqualTo("orders-consumer");
        assertThat(groups.get(0).state()).isEqualTo("Stable");
        assertThat(groups.get(1).groupId()).isEqualTo("billing-group");
        assertThat(groups.get(1).state()).isEqualTo("Empty");
    }

    @Test
    void shouldParseDescribeGroup() {
        String sample = """
                Consumer group 'orders-consumer' has no active members.

                GROUP           TOPIC   PARTITION  CURRENT-OFFSET  LOG-END-OFFSET  LAG  CONSUMER-ID  HOST  CLIENT-ID
                orders-consumer orders  0          10              15              5    -            -     -
                orders-consumer orders  1          20              20              0    -            -     -
                """;

        ConsumerGroup group = parser.parseDescribeOutput("orders-consumer", sample);

        assertThat(group.groupId()).isEqualTo("orders-consumer");
        assertThat(group.state()).isEqualTo("EMPTY");
        assertThat(group.totalLag()).isEqualTo(5L);
        assertThat(group.offsets()).hasSize(2);
        assertThat(group.offsets().get(0).lag()).isEqualTo(5L);
        assertThat(group.offsets().get(0).consumerId()).isNull();
    }
}
