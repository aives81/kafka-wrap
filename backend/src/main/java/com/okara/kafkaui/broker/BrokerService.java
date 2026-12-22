package com.okara.kafkaui.broker;

import com.okara.kafkaui.shared.cli.CliResult;
import com.okara.kafkaui.shared.cli.KafkaCliExecutor;
import com.okara.kafkaui.shared.dto.ApiResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service de consultation des Brokers et du Quorum KRaft via les scripts CLI officiels Kafka.
 */
@Service
public class BrokerService {

    private static final String BROKER_API_VERSIONS_SCRIPT = "kafka-broker-api-versions.sh";
    private static final String METADATA_QUORUM_SCRIPT = "kafka-metadata-quorum.sh";

    private final KafkaCliExecutor cliExecutor;
    private final BrokerOutputParser outputParser;

    public BrokerService(KafkaCliExecutor cliExecutor, BrokerOutputParser outputParser) {
        this.cliExecutor = cliExecutor;
        this.outputParser = outputParser;
    }

    public ApiResponse<List<Broker>> listBrokers() {
        CliResult result = cliExecutor.execute(BROKER_API_VERSIONS_SCRIPT, List.of());
        List<Broker> brokers = outputParser.parseBrokerApiVersions(result.output());
        return ApiResponse.ok(brokers, result);
    }

    public ApiResponse<Broker.QuorumInfo> describeQuorum() {
        CliResult result = cliExecutor.execute(METADATA_QUORUM_SCRIPT, List.of("describe", "--status"));
        Broker.QuorumInfo quorum = outputParser.parseQuorumStatus(result.output());
        return ApiResponse.ok(quorum, result);
    }
}
