package com.okara.kafkaui.broker;

import com.okara.kafkaui.shared.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/brokers")
public class BrokerController {

    private final BrokerService brokerService;

    public BrokerController(BrokerService brokerService) {
        this.brokerService = brokerService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Broker>>> listBrokers() {
        return ResponseEntity.ok(brokerService.listBrokers());
    }

    @GetMapping("/quorum")
    public ResponseEntity<ApiResponse<Broker.QuorumInfo>> describeQuorum() {
        return ResponseEntity.ok(brokerService.describeQuorum());
    }
}
