package serviceformations.apichatbot.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Agent conversationnel : envoie le message au LLM avec l'identifiant de conversation
 * (pour la mémoire) et laisse le modèle appeler les outils métier si nécessaire.
 * Les nouvelles tentatives sur erreur 429 sont gérées par Spring AI (voir spring.ai.retry.*).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LearningAgent {

    private final ChatClient chatClient;

    public String chat(String conversationId, String message) {
        try {
            return chatClient.prompt()
                    .user(message)
                    .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Erreur lors de l'appel au LLM (conversation {})", conversationId, e);
            return friendlyError(e);
        }
    }

    /**
     * Version streaming. Le RetryTemplate de Spring AI ne couvre pas le streaming : on relance donc
     * nous-mêmes en cas de quota dépassé (429), uniquement si aucun morceau n'a encore été envoyé
     * (sinon le client recevrait du texte en double).
     */
    public Flux<String> chatStream(String conversationId, String message) {
        AtomicBoolean started = new AtomicBoolean(false);
        return Flux.defer(() -> chatClient.prompt()
                        .user(message)
                        .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                        .stream()
                        .content())
                .doOnNext(chunk -> started.set(true))
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(3))
                        .maxBackoff(Duration.ofSeconds(15))
                        .filter(e -> !started.get() && isRateLimit(e))
                        .doBeforeRetry(signal -> log.warn("Quota LLM atteint, nouvelle tentative {} (conversation {})",
                                signal.totalRetries() + 1, conversationId)))
                .onErrorResume(e -> {
                    log.error("Erreur lors du streaming LLM (conversation {})", conversationId, e);
                    return Flux.just(friendlyError(e));
                });
    }

    /** Message lisible pour l'utilisateur, sans exposer les détails techniques de l'erreur. */
    static String friendlyError(Throwable e) {
        if (isRateLimit(e)) {
            return "⏳ Le service IA est très sollicité en ce moment. Réessayez dans quelques secondes.";
        }
        return "Désolé, je n'ai pas pu traiter votre demande. Réessayez ou reformulez votre question.";
    }

    static boolean isRateLimit(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            String msg = String.valueOf(t.getMessage()).toLowerCase();
            if (msg.contains("429") || msg.contains("rate limit") || msg.contains("too_many_requests")) {
                return true;
            }
        }
        return false;
    }
}
