package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class LevelLimitVisitorTest {

    private Scenario createNestedScenario() {
        Step level3 = new Step("Level 3 step");
        Step level2 = new Step("FOR EACH item:", Collections.singletonList(level3));
        Step level1Branch = new Step("IF: condition", Collections.singletonList(level2));
        return new Scenario(
                "Nested",
                Collections.singletonList(new Actor("User")),
                new Actor("System"),
                Arrays.asList(new Step("Level 1 step"), level1Branch)
        );
    }

    @Test
    void levelOneKeepsOnlyTopLevelSteps() {
        Scenario scenario = createNestedScenario();
        LevelLimitVisitor visitor = new LevelLimitVisitor(1);

        scenario.accept(visitor);
        Scenario result = visitor.getLimitedScenario();

        assertEquals(2, result.getSteps().size());
        assertFalse(result.getSteps().get(1).hasSubsteps());
    }

    @Test
    void levelTwoKeepsTopLevelAndDirectSubsteps() {
        Scenario scenario = createNestedScenario();
        LevelLimitVisitor visitor = new LevelLimitVisitor(2);

        scenario.accept(visitor);
        Scenario result = visitor.getLimitedScenario();

        Step branch = result.getSteps().get(1);
        assertEquals(1, branch.getSubsteps().size());
        assertFalse(branch.getSubsteps().get(0).hasSubsteps());
    }

    @Test
    void levelGreaterThanDepthKeepsFullScenario() {
        Scenario scenario = createNestedScenario();
        LevelLimitVisitor visitor = new LevelLimitVisitor(10);

        scenario.accept(visitor);
        Scenario result = visitor.getLimitedScenario();

        assertEquals(scenario, result);
    }

    @Test
    void invalidLevelThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new LevelLimitVisitor(0));
    }
}