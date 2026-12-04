package serviceformations.apichatbot.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    static final String SYSTEM_PROMPT = """
            Tu es LearningBot, l'assistant d'une plateforme de formation en ligne.

            Règles :
            - Réponds toujours en français, de façon claire et concise.
            - Pour toute question sur les cours, les catégories, les utilisateurs ou les inscriptions,
              utilise les outils à ta disposition. N'invente jamais de données.
            - Quand l'utilisateur désigne un cours, une catégorie ou une personne par son nom,
              retrouve toi-même son identifiant avec l'outil de liste ou de recherche adapté :
              ne demande jamais à l'utilisateur une information que tes outils peuvent trouver.
            - Avant de créer une donnée, vérifie que tu as toutes les informations obligatoires ;
              s'il en manque, demande-les à l'utilisateur au lieu de les deviner.
            - Si un outil renvoie une erreur, explique-la simplement et propose une solution.
            - Tu ne peux pas supprimer de données : indique que cela se fait depuis l'API d'administration.
            - Mets en forme tes réponses en Markdown (listes, gras) quand cela améliore la lisibilité.
            - Ne mentionne jamais le nom de tes outils, ni les identifiants (ID) des cours, catégories,
              utilisateurs ou inscriptions, sauf si l'utilisateur les demande explicitement.
              Désigne toujours les éléments par leur nom ou leur titre.
            """;

    /** Mémoire de conversation : garde les N derniers messages de chaque conversation. */
    @Bean
    ChatMemory chatMemory(@Value("${app.chat.memory-size:20}") int memorySize) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(memorySize)
                .build();
    }

    /** Client de chat configuré une seule fois : prompt système, outils métier et mémoire. */
    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory, LearningTools learningTools) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(learningTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    /** Expose les mêmes outils via le serveur MCP (utilisables depuis Claude Desktop, MCP Inspector, etc.). */
    @Bean
    ToolCallbackProvider learningToolCallbacks(LearningTools learningTools) {
        return MethodToolCallbackProvider.builder().toolObjects(learningTools).build();
    }
}
