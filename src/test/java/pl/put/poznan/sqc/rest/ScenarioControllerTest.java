package pl.put.poznan.sqc.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.put.poznan.sqc.logic.ScenarioParser;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for {@link ScenarioController} and {@link ScenarioExceptionHandler}.
 */
class ScenarioControllerTest {

    private static final String VALID_SCENARIO_JSON =
            "{\n"
            + "  \"title\": \"Dodanie książki\",\n"
            + "  \"actors\": [\"Bibliotekarz\"],\n"
            + "  \"systemActor\": \"System\",\n"
            + "  \"steps\": [\n"
            + "    {\"text\": \"Bibliotekarz wybiera opcje dodania nowej pozycji książkowej\"},\n"
            + "    {\n"
            + "      \"text\": \"IF: Bibliotekarz pragnie dodać egzemplarze książki\",\n"
            + "      \"substeps\": [\n"
            + "        {\"text\": \"Bibliotekarz wybiera opcję definiowania egzemplarzy\"}\n"
            + "      ]\n"
            + "    }\n"
            + "  ]\n"
            + "}";

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json().build();
        ScenarioParser parser = new ScenarioParser(objectMapper);
        ScenarioController controller = new ScenarioController(parser);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ScenarioExceptionHandler())
                .build();
    }

    @Test
    void shouldAcceptValidScenarioJsonAndReturnJsonResponse() throws Exception {
        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SCENARIO_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Dodanie książki"))
                .andExpect(jsonPath("$.actors[0]").value("Bibliotekarz"))
                .andExpect(jsonPath("$.systemActor").value("System"))
                .andExpect(jsonPath("$.steps", hasSize(2)))
                .andExpect(jsonPath("$.steps[1].substeps[0].text")
                        .value("Bibliotekarz wybiera opcję definiowania egzemplarzy"));
    }

    @Test
    void shouldReturn400WithJsonErrorOnMalformedJson() throws Exception {
        String malformedJson = "{\"title\": \"Broken\", \"steps\": [";

        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("Invalid scenario JSON")));
    }

    @Test
    void shouldReturn400WithJsonErrorOnEmptyBody() throws Exception {
        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Scenario JSON must not be null or blank"));
    }

    @Test
    void shouldReturn400WithJsonErrorOnInvalidFieldType() throws Exception {
        String wrongTypeJson = "{\"title\": \"Test\", \"actors\": \"not-an-array\"}";

        mockMvc.perform(post("/api/scenarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wrongTypeJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("Invalid scenario JSON")));
    }
}
