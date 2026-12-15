package pl.put.poznan.sqc.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ScenarioVisitorEndpointsTest {

    private MockMvc mockMvc;

    private static final String SAMPLE_JSON =
            "{"
            + "\"title\":\"Dodanie książki\","
            + "\"actors\":[\"Bibliotekarz\"],"
            + "\"systemActor\":\"System\","
            + "\"steps\":["
            + "  {\"text\":\"Bibliotekarz wybiera opcję\"},"
            + "  {\"text\":\"IF: Bibliotekarz dodaje egzemplarze\",\"substeps\":["
            + "    {\"text\":\"FOR EACH egzemplarz:\",\"substeps\":["
            + "      {\"text\":\"System zapisuje egzemplarz\"}"
            + "    ]}"
            + "  ]}"
            + "]"
            + "}";

    @BeforeEach
    void setUp() {
        ScenarioController controller = new ScenarioController(new ObjectMapper());
        this.mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void stepCountEndpointReturnsCountInJson() throws Exception {
        mockMvc.perform(post("/api/scenarios/step-count")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SAMPLE_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stepCount").value(4));
    }

    @Test
    void keywordCountEndpointReturnsCountInJson() throws Exception {
        mockMvc.perform(post("/api/scenarios/keyword-count")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SAMPLE_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keywordCount").value(2));
    }

    @Test
    void limitLevelEndpointReturnsTruncatedScenarioJson() throws Exception {
        mockMvc.perform(post("/api/scenarios/limit-level")
                        .param("level", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SAMPLE_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dodanie książki"))
                .andExpect(jsonPath("$.steps.length()").value(2))
                .andExpect(jsonPath("$.steps[1].substeps").doesNotExist());
    }
}