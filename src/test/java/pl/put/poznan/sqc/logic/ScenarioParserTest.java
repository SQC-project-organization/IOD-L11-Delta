package pl.put.poznan.sqc.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for parsing and serializing {@link Scenario} JSON representations
 * using Spring Boot's Jackson {@link ObjectMapper}.
 */
class ScenarioParserTest {

    private static final String README_SCENARIO_JSON =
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

    private ScenarioParser parser;

    @BeforeEach
    void setUp() {
        ObjectMapper springMapper = Jackson2ObjectMapperBuilder.json().build();
        parser = new ScenarioParser(springMapper);
    }

    @Test
    void shouldParseReadmeScenarioJsonIntoModel() throws JsonProcessingException {
        Scenario parsed = parser.parse(README_SCENARIO_JSON);

        Scenario expected = buildExpectedReadmeScenario();
        assertEquals(expected, parsed);

        assertEquals("Dodanie książki", parsed.getTitle());
        assertEquals(Collections.singletonList(new Actor("Bibliotekarz")), parsed.getActors());
        assertEquals(new Actor("System"), parsed.getSystemActor());
        assertEquals(6, parsed.getSteps().size());

        Step ifStep = parsed.getSteps().get(3);
        assertEquals(3, ifStep.getSubsteps().size());

        Step forEachStep = ifStep.getSubsteps().get(2);
        assertEquals("FOR EACH egzemplarz:", forEachStep.getText());
        assertEquals(4, forEachStep.getSubsteps().size());
        assertEquals(
                "System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy.",
                forEachStep.getSubsteps().get(3).getText()
        );
    }

    @Test
    void shouldParseEmptyScenario() throws JsonProcessingException {
        String emptyJson = "{\"title\": \"Pusty scenariusz\", \"actors\": [], \"systemActor\": \"System\", \"steps\": []}";

        Scenario scenario = parser.parse(emptyJson);

        assertEquals("Pusty scenariusz", scenario.getTitle());
        assertTrue(scenario.getActors().isEmpty());
        assertEquals(new Actor("System"), scenario.getSystemActor());
        assertTrue(scenario.getSteps().isEmpty());
    }

    @Test
    void shouldRoundTripScenarioThroughJson() throws JsonProcessingException {
        Scenario original = buildExpectedReadmeScenario();

        String json = parser.toJson(original);
        Scenario restored = parser.parse(json);

        assertEquals(original, restored);
    }

    @Test
    void shouldRejectNullOrBlankJson() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(null));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("   "));
    }

    @Test
    void shouldThrowOnMalformedJson() {
        String malformedJson = "{\"title\": \"Broken\", \"steps\": [";
        assertThrows(JsonProcessingException.class, () -> parser.parse(malformedJson));
    }

    @Test
    void shouldWorkWithDefaultObjectMapperConstructor() throws JsonProcessingException {
        ScenarioParser defaultParser = new ScenarioParser();
        Scenario parsed = defaultParser.parse(README_SCENARIO_JSON);

        assertEquals(buildExpectedReadmeScenario(), parsed);
    }

    private Scenario buildExpectedReadmeScenario() {
        Step forEachStep = new Step("FOR EACH egzemplarz:", Arrays.asList(
                new Step("Bibliotekarz wybiera opcję dodania egzemplarza"),
                new Step("System prosi o podanie danych egzemplarza"),
                new Step("Bibliotekarz podaje dane egzemplarza i zatwierdza."),
                new Step("System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy.")
        ));

        Step ifStep = new Step("IF: Bibliotekarz pragnie dodać egzemplarze książki", Arrays.asList(
                new Step("Bibliotekarz wybiera opcję definiowania egzemplarzy"),
                new Step("System prezentuje zdefiniowane egzemplarze"),
                forEachStep
        ));

        return new Scenario(
                "Dodanie książki",
                Collections.singletonList(new Actor("Bibliotekarz")),
                new Actor("System"),
                Arrays.asList(
                        new Step("Bibliotekarz wybiera opcje dodania nowej pozycji książkowej"),
                        new Step("Wyświetla się formularz."),
                        new Step("Bibliotekarz podaje dane książki."),
                        ifStep,
                        new Step("Bibliotekarz zatwierdza dodanie książki."),
                        new Step("System informuje o poprawnym dodaniu książki.")
                )
        );
    }
}
