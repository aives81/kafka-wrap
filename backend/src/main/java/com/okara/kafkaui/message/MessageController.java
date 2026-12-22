package com.okara.kafkaui.message;

import com.okara.kafkaui.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/produce")
    public ResponseEntity<ApiResponse<Map<String, Object>>> produce(@Valid @RequestBody ProduceRequest request) {
        return ResponseEntity.ok(messageService.produce(request.topic(), request.key(), request.value()));
    }

    @GetMapping("/consume")
    public ResponseEntity<ApiResponse<List<KafkaMessage>>> consume(
            @RequestParam("topic") String topic,
            @RequestParam(name = "fromBeginning", defaultValue = "true") boolean fromBeginning,
            @RequestParam(name = "maxMessages", defaultValue = "20") int maxMessages
    ) {
        return ResponseEntity.ok(messageService.consume(topic, fromBeginning, maxMessages));
    }

    public record ProduceRequest(
            @NotBlank(message = "Le topic cible est obligatoire.")
            String topic,

            String key,

            @NotBlank(message = "Le contenu du message est obligatoire.")
            String value
    ) {
    }
}
