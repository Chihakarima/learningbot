package serviceformations.apichatbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ChatDtos {

    private ChatDtos() {
    }

    public record ChatRequest(
            @NotBlank(message = "Le message est obligatoire")
            @Size(max = 2000, message = "Le message ne doit pas dépasser 2000 caractères")
            String message,
            /* Identifiant de conversation : permet à l'agent de se souvenir des échanges précédents. */
            @Size(max = 100)
            String conversationId
    ) {
    }

    public record ChatResponse(String conversationId, String reply) {
    }
}
