package pl.put.poznan.sqc.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.put.poznan.transformer.app.TextTransformerApplication;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full Spring Boot integration tests for SQC REST endpoints.
 */
@SpringBootTest(classes = TextTransformerApplication.class)
@AutoConfigureMockMvc
class ScenarioControllerIntegrationTest {

    private static final String VALID_NESTED_SCENARIO_JSON =
            "{\n"
            + "  \"title\": \"Dodanie książki\",\n"
            + "  \"actors\": [\"Bibliotekarz\"],\n"
            + "  \"systemActor\": \"System\",\n"
            + "  \"steps\": [\n"
            + "    {\"text\": \"Bibliotekarz wybiera opcje dodania nowej pozycji książkowej\"},\n"
            + "    {\"text\": \"Wyświetla się formularz.\"},\n"
            + "    {\"text\": \"Bibliotekarz podaje dane książki.\"},\n"
            + "    {\n"
            + "      \"text\": \"IF: Bibliotekarz pragnie dodać egzemplarze książki\",\n"
            + "      \"substeps\": [\n"
            + "        {\"text\": \"Bibliotekarz wybiera opcję definiowania egzemplarzy\"},\n"
            + "        {\"text\": \"System prezentuje zdefiniowane egzemplarze\"},\n"
            + "        {\n"
            + "          \"text\": \"FOR EACH egzemplarz:\",\n"
            + "          \"substeps\": [\n"
            + "            {\"text\": \"Bibliotekarz wybiera opcję dodania egzemplarza\"},\n"
            + "            {\"text\": \"System prosi o podanie danych egzemplarza\"},\n"
            + "            {\"text\": \"Bibliotekarz podaje dane egzemplarza i zatwierdza.\"},\n"
            + "            {\"text\": \"System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy.\"}\n"
            + "          ]\n"
            + "        }\n"
            + "      ]\n"
            + "    },\n"
            + "    {\"text\": \"Bibliotekarz zatwierdza dodanie książki.\"},\n"
            + "    {\"text\": \"System informuje o poprawnym dodaniu książki.\"}\n"
            + "  ]\n"
            + "}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void postScenarios_withValidNestedScenarioJson_returns200AndJsonBody() throws Exception {
        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(VALID_NESTED_SCENARIO_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Dodanie książki"))
                .andExpect(jsonPath("$.actors", hasSize(1)))
                .andExpect(jsonPath("$.actors[0]").value("Bibliotekarz"))
                .andExpect(jsonPath("$.systemActor").value("System"))
                .andExpect(jsonPath("$.steps", hasSize(6)))
                .andExpect(jsonPath("$.steps[3].text")
                        .value("IF: Bibliotekarz pragnie dodać egzemplarze książki"))
                .andExpect(jsonPath("$.steps[3].substeps[2].text")
                        .value("FOR EACH egzemplarz:"))
                .andExpect(jsonPath("$.steps[3].substeps[2].substeps", hasSize(4)));
    }

    @Test
    void postScenarios_withMinimalEmptyStepsScenario_returns200AndJsonBody() throws Exception {
        String minimalJson = "{\"title\": \"Pusty scenariusz\", \"actors\": [], \"systemActor\": \"System\", \"steps\": []}";

        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(minimalJson))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Pusty scenariusz"))
                .andExpect(jsonPath("$.actors", hasSize(0)))
                .andExpect(jsonPath("$.systemActor").value("System"))
                .andExpect(jsonPath("$.steps", hasSize(0)));
    }

    @Test
    void postScenarios_withMalformedSyntaxJson_returns400WithJsonErrorDetails() throws Exception {
        String malformedJson = "{\"title\": \"Broken\", \"steps\": [";

        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("Invalid scenario JSON")))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void postScenarios_withInvalidFieldTypes_returns400WithJsonErrorDetails() throws Exception {
        String invalidTypeJson = "{\"title\": \"Test\", \"actors\": \"not-an-array\"}";

        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidTypeJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("Invalid scenario JSON")));
    }

    @Test
    void postScenarios_withEmptyOrBlankBody_returns400WithJsonErrorDetails() throws Exception {
        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("   "))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Scenario JSON must not be null or blank"));
    }

    @Test
    void postScenarios_withUnsupportedMediaType_returns415() throws Exception {
        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text payload"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void getScenarios_returns405MethodNotAllowed() throws Exception {
        mockMvc.perform(get("/api/scenarios"))
                .andExpect(status().isMethodNotAllowed());
    }
}
