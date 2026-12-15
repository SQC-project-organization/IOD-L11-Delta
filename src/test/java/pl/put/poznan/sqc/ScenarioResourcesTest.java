package pl.put.poznan.sqc;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.logic.ScenarioParser;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.visitor.KeywordCountVisitor;
import pl.put.poznan.sqc.visitor.StepCountVisitor;
import pl.put.poznan.sqc.visitor.StepsWithoutActorVisitor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Verifies the sample scenarios stored as JSON files in
 * {@code src/test/resources/scenarios}. Each file is loaded from the classpath,
 * parsed with {@link ScenarioParser} and analysed with
 * {@link StepCountVisitor}, {@link KeywordCountVisitor} and
 * {@link StepsWithoutActorVisitor}. Expected values were counted by hand.
 */
class ScenarioResourcesTest {

    private static final ScenarioParser PARSER = new ScenarioParser();

    private static Scenario load(String name) throws IOException {
        try (InputStream in = ScenarioResourcesTest.class.getResourceAsStream("/scenarios/" + name)) {
            assertNotNull(in, "Missing resource: " + name);
            return PARSER.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void emptyScenarioHasNoSteps() throws IOException {
        Scenario scenario = load("empty.json");
        StepCountVisitor steps = new StepCountVisitor();
        KeywordCountVisitor keywords = new KeywordCountVisitor();
        StepsWithoutActorVisitor withoutActor = new StepsWithoutActorVisitor();

        scenario.accept(steps);
        scenario.accept(keywords);
        scenario.accept(withoutActor);

        assertEquals(0, steps.getStepCount());
        assertEquals(0, keywords.getKeywordCount());
        assertEquals(Collections.emptyList(), withoutActor.getStepsWithoutActor());
    }

    @Test
    void flatScenarioHasFourStepsAllWithActor() throws IOException {
        Scenario scenario = load("flat.json");
        StepCountVisitor steps = new StepCountVisitor();
        KeywordCountVisitor keywords = new KeywordCountVisitor();
        StepsWithoutActorVisitor withoutActor = new StepsWithoutActorVisitor();

        scenario.accept(steps);
        scenario.accept(keywords);
        scenario.accept(withoutActor);

        assertEquals(4, steps.getStepCount());
        assertEquals(0, keywords.getKeywordCount());
        assertEquals(Collections.emptyList(), withoutActor.getStepsWithoutActor());
    }

    @Test
    void nestedScenarioCountsAllLevels() throws IOException {
        Scenario scenario = load("nested.json");
        StepCountVisitor steps = new StepCountVisitor();
        KeywordCountVisitor keywords = new KeywordCountVisitor();
        StepsWithoutActorVisitor withoutActor = new StepsWithoutActorVisitor();

        scenario.accept(steps);
        scenario.accept(keywords);
        scenario.accept(withoutActor);

        // 6 top-level + 3 under IF + 4 under FOR EACH + top-level ELSE
        assertEquals(14, steps.getStepCount());
        // IF, FOR EACH, ELSE
        assertEquals(3, keywords.getKeywordCount());
        assertEquals(
                Arrays.asList("Wyświetla się formularz.", "FOR EACH egzemplarz:"),
                withoutActor.getStepsWithoutActor());
    }
}
