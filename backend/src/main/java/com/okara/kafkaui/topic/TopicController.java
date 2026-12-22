package com.okara.kafkaui.topic;

import com.okara.kafkaui.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Topic>>> listTopics(
            @RequestParam(name = "includeInternal", defaultValue = "false") boolean includeInternal
    ) {
        return ResponseEntity.ok(topicService.listTopics(includeInternal));
    }

    @GetMapping("/{name}")
    public ResponseEntity<ApiResponse<Topic>> describeTopic(@PathVariable String name) {
        return ResponseEntity.ok(topicService.describeTopic(name));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Topic>> createTopic(@Valid @RequestBody CreateTopicRequest request) {
        ApiResponse<Topic> response = topicService.createTopic(
                request.name(),
                request.partitions(),
                request.replicationFactor()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{name}/partitions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePartitions(
            @PathVariable String name,
            @Valid @RequestBody UpdatePartitionsRequest request
    ) {
        return ResponseEntity.ok(topicService.updatePartitions(name, request.partitions()));
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteTopic(@PathVariable String name) {
        return ResponseEntity.ok(topicService.deleteTopic(name));
    }

    public record CreateTopicRequest(
            @NotBlank(message = "Le nom du topic est obligatoire.")
            String name,

            @Min(value = 1, message = "Le nombre de partitions doit être au moins 1.")
            int partitions,

            @Min(value = 1, message = "Le facteur de réplication doit être au moins 1.")
            int replicationFactor
    ) {
    }

    public record UpdatePartitionsRequest(
            @Min(value = 1, message = "Le nombre de partitions doit être au moins 1.")
            int partitions
    ) {
    }
}
