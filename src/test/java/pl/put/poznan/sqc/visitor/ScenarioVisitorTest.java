package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying the Visitor pattern implementation ({@link ScenarioVisitor})
 * across {@link Scenario} and nested {@link Step} hierarchies.
 */
class ScenarioVisitorTest {

    /**
     * Example visitor that records the visited scenario title and every visited step text
     * in traversal order.
     */
    private static class CollectingVisitor implements ScenarioVisitor {

        private String visitedTitle;
        private int scenarioVisitCount;
        private final List<String> visitedSteps = new ArrayList<>();

        @Override
        public void visit(Scenario scenario) {
            this.visitedTitle = scenario.getTitle();
            this.scenarioVisitCount++;
        }

        @Override
        public void visit(Step step) {
            this.visitedSteps.add(step.getText());
        }

        public String getVisitedTitle() {
            return visitedTitle;
        }

        public int getScenarioVisitCount() {
            return scenarioVisitCount;
        }

        public List<String> getVisitedSteps() {
            return Collections.unmodifiableList(visitedSteps);
        }
    }

    @Test
    void shouldVisitScenarioAndAllNestedStepsInPreOrder() {
        Step forEachStep = new Step("FOR EACH egzemplarz:", Arrays.asList(
                new Step("Krok 4.3.1"),
                new Step("Krok 4.3.2")
        ));
        Step ifStep = new Step("IF: warunek", Arrays.asList(
                new Step("Krok 4.1"),
                forEachStep
        ));
        Scenario scenario = new Scenario(
                "Dodanie książki",
                Collections.singletonList(new Actor("Bibliotekarz")),
                new Actor("System"),
                Arrays.asList(
                        new Step("Krok 1"),
                        ifStep,
                        new Step("Krok 5")
                )
        );

        CollectingVisitor visitor = new CollectingVisitor();
        scenario.accept(visitor);

        assertEquals(1, visitor.getScenarioVisitCount());
        assertEquals("Dodanie książki", visitor.getVisitedTitle());
        assertEquals(
                Arrays.asList(
                        "Krok 1",
                        "IF: warunek",
                        "Krok 4.1",
                        "FOR EACH egzemplarz:",
                        "Krok 4.3.1",
                        "Krok 4.3.2",
                        "Krok 5"
                ),
                visitor.getVisitedSteps()
        );
    }

    @Test
    void shouldVisitOnlyScenarioWhenEmpty() {
        Scenario emptyScenario = new Scenario(
                "Pusty scenariusz",
                Collections.emptyList(),
                new Actor("System"),
                Collections.emptyList()
        );

        CollectingVisitor visitor = new CollectingVisitor();
        emptyScenario.accept(visitor);

        assertEquals(1, visitor.getScenarioVisitCount());
        assertEquals("Pusty scenariusz", visitor.getVisitedTitle());
        assertTrue(visitor.getVisitedSteps().isEmpty());
    }

    @Test
    void shouldVisitSingleStepAndItsSubstepsDirectly() {
        Step rootStep = new Step("Poziom 1", Collections.singletonList(
                new Step("Poziom 2", Collections.singletonList(
                        new Step("Poziom 3", Collections.singletonList(
                                new Step("Poziom 4")
                        ))
                ))
        ));

        CollectingVisitor visitor = new CollectingVisitor();
        rootStep.accept(visitor);

        assertEquals(0, visitor.getScenarioVisitCount());
        assertEquals(
                Arrays.asList("Poziom 1", "Poziom 2", "Poziom 3", "Poziom 4"),
                visitor.getVisitedSteps()
        );
    }

    @Test
    void shouldRejectNullVisitor() {
        Scenario scenario = new Scenario();
        Step step = new Step("Krok");

        assertThrows(NullPointerException.class, () -> scenario.accept(null));
        assertThrows(NullPointerException.class, () -> step.accept(null));
    }
}
