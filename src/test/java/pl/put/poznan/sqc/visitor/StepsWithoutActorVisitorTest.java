package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StepsWithoutActorVisitorTest {

    private Scenario scenarioWithSteps(Step... steps) {
        return new Scenario(
                "Actor check",
                Arrays.asList(new Actor("Bibliotekarz"), new Actor("Czytelnik")),
                new Actor("System"),
                Arrays.asList(steps)
        );
    }

    @Test
    void allStepsStartingWithActorReturnEmptyList() {
        Scenario scenario = scenarioWithSteps(
                new Step("Bibliotekarz wybiera opcje"),
                new Step("System wyswietla formularz"),
                new Step("Czytelnik podaje dane")
        );
        StepsWithoutActorVisitor visitor = new StepsWithoutActorVisitor();

        scenario.accept(visitor);

        assertTrue(visitor.getStepsWithoutActor().isEmpty());
    }

    @Test
    void returnsInvalidStepsFromAllNestingLevels() {
        Step nested = new Step("FOR EACH: System przetwarza", Arrays.asList(
                new Step("System prosi o dane"),
                new Step("Brak aktora na poziomie 3")
        ));
        Step middle = new Step("IF: Bibliotekarz pragnie dodac egzemplarze", Arrays.asList(
                new Step("Wybor z listy"),
                nested
        ));
        Scenario scenario = scenarioWithSteps(
                new Step("Bibliotekarz zaczyna"),
                middle,
                new Step("System konczy")
        );
        StepsWithoutActorVisitor visitor = new StepsWithoutActorVisitor();

        scenario.accept(visitor);

        List<String> expected = Arrays.asList(
                "Wybor z listy",
                "Brak aktora na poziomie 3"
        );
        assertEquals(expected, visitor.getStepsWithoutActor());
    }

    @Test
    void keywordPrefixedStepWithActorAfterKeywordIsValid() {
        Scenario scenario = scenarioWithSteps(
                new Step("IF: Bibliotekarz dodaje egzemplarze", Collections.singletonList(
                        new Step("ELSE: System pomija")
                )),
                new Step("FOR EACH: System zapisuje"),
                new Step("IF Czytelnik akceptuje")
        );
        StepsWithoutActorVisitor visitor = new StepsWithoutActorVisitor();

        scenario.accept(visitor);

        assertTrue(visitor.getStepsWithoutActor().isEmpty());
    }

    @Test
    void keywordPrefixedStepWithoutActorIsReported() {
        Scenario scenario = scenarioWithSteps(
                new Step("IF: warunek spelniony"),
                new Step("FOR EACH egzemplarz:")
        );
        StepsWithoutActorVisitor visitor = new StepsWithoutActorVisitor();

        scenario.accept(visitor);

        List<String> expected = Arrays.asList(
                "IF: warunek spelniony",
                "FOR EACH egzemplarz:"
        );
        assertEquals(expected, visitor.getStepsWithoutActor());
    }

    @Test
    void actorNameMustMatchWholeWord() {
        Scenario scenario = scenarioWithSteps(
                new Step("Systemowy komunikat"),
                new Step("Bibliotekarze pracuja")
        );
        StepsWithoutActorVisitor visitor = new StepsWithoutActorVisitor();

        scenario.accept(visitor);

        assertEquals(2, visitor.getStepsWithoutActor().size());
    }

    @Test
    void visitorResetsResultBetweenScenarios() {
        StepsWithoutActorVisitor visitor = new StepsWithoutActorVisitor();
        Scenario withError = scenarioWithSteps(new Step("Brak aktora"));
        Scenario withoutErrors = scenarioWithSteps(new Step("System dziala"));

        withError.accept(visitor);
        assertEquals(1, visitor.getStepsWithoutActor().size());

        withoutErrors.accept(visitor);
        assertTrue(visitor.getStepsWithoutActor().isEmpty());
    }
}
