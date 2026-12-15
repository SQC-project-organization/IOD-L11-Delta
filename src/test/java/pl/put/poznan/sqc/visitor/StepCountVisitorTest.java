package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StepCountVisitorTest {

    @Test
    void emptyScenarioReturnsZero() {
        Scenario scenario = new Scenario("Empty", Collections.emptyList(), new Actor("System"), Collections.emptyList());
        StepCountVisitor visitor = new StepCountVisitor();

        scenario.accept(visitor);

        assertEquals(0, visitor.getStepCount());
    }

    @Test
    void flatScenarioCountsTopLevelSteps() {
        Scenario scenario = new Scenario(
                "Flat",
                Collections.singletonList(new Actor("User")),
                new Actor("System"),
                Arrays.asList(new Step("User logs in"), new Step("System validates"), new Step("User sees dashboard"))
        );
        StepCountVisitor visitor = new StepCountVisitor();

        scenario.accept(visitor);

        assertEquals(3, visitor.getStepCount());
    }

    @Test
    void nestedScenarioCountsAllLevels() {
        Step deepSubstep = new Step("System saves item");
        Step nestedBranch = new Step("FOR EACH item:", Collections.singletonList(deepSubstep));
        Step ifStep = new Step("IF: User adds items", Arrays.asList(new Step("User clicks add"), nestedBranch));
        Scenario scenario = new Scenario(
                "Nested",
                Collections.singletonList(new Actor("User")),
                new Actor("System"),
                Arrays.asList(new Step("User opens form"), ifStep, new Step("System confirms"))
        );
        StepCountVisitor visitor = new StepCountVisitor();

        scenario.accept(visitor);

        assertEquals(6, visitor.getStepCount());
    }
}