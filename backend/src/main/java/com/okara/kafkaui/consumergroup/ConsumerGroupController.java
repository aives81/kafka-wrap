package com.okara.kafkaui.consumergroup;

import com.okara.kafkaui.shared.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consumer-groups")
public class ConsumerGroupController {

    private final ConsumerGroupService consumerGroupService;

    public ConsumerGroupController(ConsumerGroupService consumerGroupService) {
        this.consumerGroupService = consumerGroupService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConsumerGroup.Summary>>> listGroups() {
        return ResponseEntity.ok(consumerGroupService.listGroups());
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<ApiResponse<ConsumerGroup>> describeGroup(@PathVariable String groupId) {
        return ResponseEntity.ok(consumerGroupService.describeGroup(groupId));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteGroup(@PathVariable String groupId) {
        return ResponseEntity.ok(consumerGroupService.deleteGroup(groupId));
    }
}
