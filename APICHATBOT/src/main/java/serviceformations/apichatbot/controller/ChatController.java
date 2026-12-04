package serviceformations.apichatbot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import serviceformations.apichatbot.ai.LearningAgent;
import serviceformations.apichatbot.dto.ChatDtos.ChatRequest;
import serviceformations.apichatbot.dto.ChatDtos.ChatResponse;

import java.util.UUID;

@Tag(name = "Chat", description = "Agent IA LearningBot")
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final LearningAgent learningAgent;

    @Operation(summary = "Envoie un message à l'agent et renvoie sa réponse complète")
    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String conversationId = conversationIdOf(request);
        return new ChatResponse(conversationId, learningAgent.chat(conversationId, request.message()));
    }

    @Operation(summary = "Envoie un message à l'agent et renvoie sa réponse au fil de l'eau (streaming texte)")
    @PostMapping(value = "/stream", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> chatStream(@Valid @RequestBody ChatRequest request) {
        return learningAgent.chatStream(conversationIdOf(request), request.message());
    }

    private static String conversationIdOf(ChatRequest request) {
        return request.conversationId() == null || request.conversationId().isBlank()
                ? UUID.randomUUID().toString()
                : request.conversationId();
    }
}
