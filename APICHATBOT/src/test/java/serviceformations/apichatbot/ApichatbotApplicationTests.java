package serviceformations.apichatbot;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ApichatbotApplicationTests {

    @Autowired
    private ToolCallbackProvider learningToolCallbacks;

    @Test
    void contextLoads() {
    }

    @Test
    void exposesBusinessToolsToTheLlmAndToMcpClients() {
        assertThat(Arrays.stream(learningToolCallbacks.getToolCallbacks())
                .map(ToolCallback::getToolDefinition)
                .map(definition -> definition.name()))
                .hasSize(13)
                .contains("listerLesCours", "creerCours", "inscrireUtilisateur", "mettreAJourProgression");
    }
}
