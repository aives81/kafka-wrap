package com.okara.kafkaui.consumergroup;

import com.okara.kafkaui.shared.cli.CliResult;
import com.okara.kafkaui.shared.cli.KafkaCliExecutor;
import com.okara.kafkaui.shared.dto.ApiResponse;
import com.okara.kafkaui.shared.validation.KafkaNameValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service de gestion des Consumer Groups via `kafka-consumer-groups.sh`.
 */
@Service
public class ConsumerGroupService {

    private static final String CONSUMER_GROUPS_SCRIPT = "kafka-consumer-groups.sh";

    private final KafkaCliExecutor cliExecutor;
    private final ConsumerGroupOutputParser outputParser;

    public ConsumerGroupService(KafkaCliExecutor cliExecutor, ConsumerGroupOutputParser outputParser) {
        this.cliExecutor = cliExecutor;
        this.outputParser = outputParser;
    }

    public ApiResponse<List<ConsumerGroup.Summary>> listGroups() {
        CliResult result = cliExecutor.execute(CONSUMER_GROUPS_SCRIPT, List.of("--list", "--state"));
        List<ConsumerGroup.Summary> groups = outputParser.parseListOutput(result.output());
        return ApiResponse.ok(groups, result);
    }

    public ApiResponse<ConsumerGroup> describeGroup(String groupId) {
        String validGroupId = KafkaNameValidator.validateGroupId(groupId);
        CliResult result = cliExecutor.execute(CONSUMER_GROUPS_SCRIPT, List.of("--describe", "--group", validGroupId));
        ConsumerGroup detail = outputParser.parseDescribeOutput(validGroupId, result.output());
        return ApiResponse.ok(detail, result);
    }

    public ApiResponse<Map<String, String>> deleteGroup(String groupId) {
        String validGroupId = KafkaNameValidator.validateGroupId(groupId);
        CliResult result = cliExecutor.execute(CONSUMER_GROUPS_SCRIPT, List.of("--delete", "--group", validGroupId));
        return ApiResponse.ok(
                Map.of(
                        "groupId", validGroupId,
                        "message", "Consumer group supprimé avec succès."
                ),
                result
        );
    }
}
