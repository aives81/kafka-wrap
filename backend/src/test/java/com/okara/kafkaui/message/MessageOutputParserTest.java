package com.okara.kafkaui.message;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MessageOutputParserTest {

    private final MessageOutputParser parser = new MessageOutputParser();

    @Test
    void shouldParseConsumeOutputAndIgnoreTimeoutFooter() {
        String sample = """
                CreateTime:1734880000000\tPartition:0\tOffset:0\torder-1\t{"amount":42}
                CreateTime:1734880001000\tPartition:1\tOffset:5\tnull\thello world
                Processed a total of 2 messages
                Error processing message, terminating consumer process:
                org.apache.kafka.common.errors.TimeoutException
                """;

        List<KafkaMessage> messages = parser.parseConsumeOutput(sample);

        assertThat(messages).hasSize(2);
        assertThat(messages.get(0).partition()).isEqualTo(0);
        assertThat(messages.get(0).offset()).isEqualTo(0L);
        assertThat(messages.get(0).timestamp()).isEqualTo(1734880000000L);
        assertThat(messages.get(0).key()).isEqualTo("order-1");
        assertThat(messages.get(0).value()).isEqualTo("{\"amount\":42}");

        assertThat(messages.get(1).key()).isNull();
        assertThat(messages.get(1).value()).isEqualTo("hello world");
    }
}
