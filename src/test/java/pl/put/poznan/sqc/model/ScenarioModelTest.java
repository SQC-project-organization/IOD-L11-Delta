package pl.put.poznan.sqc.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the scenario domain model ({@link Scenario}, {@link Step}, {@link Actor}).
 */
class ScenarioModelTest {

    @Test
    void shouldCreateScenarioFromReadme() {
        Actor librarian = new Actor("Bibliotekarz");
        Actor system = new Actor("System");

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

        List<Step> steps = Arrays.asList(
                new Step("Bibliotekarz wybiera opcje dodania nowej pozycji książkowej"),
                new Step("Wyświetla się formularz."),
                new Step("Bibliotekarz podaje dane książki."),
                ifStep,
                new Step("Bibliotekarz zatwierdza dodanie książki."),
                new Step("System informuje o poprawnym dodaniu książki.")
        );

        Scenario scenario = new Scenario(
                "Dodanie książki",
                Collections.singletonList(librarian),
                system,
                steps
        );

        assertEquals("Dodanie książki", scenario.getTitle());
        assertEquals(1, scenario.getActors().size());
        assertEquals(new Actor("Bibliotekarz"), scenario.getActors().get(0));
        assertEquals(new Actor("System"), scenario.getSystemActor());
        assertEquals(6, scenario.getSteps().size());

        // Verify level 1 -> level 2 -> level 3 nesting
        Step level1If = scenario.getSteps().get(3);
        assertEquals("IF: Bibliotekarz pragnie dodać egzemplarze książki", level1If.getText());
        assertTrue(level1If.hasSubsteps());
        assertEquals(3, level1If.getSubsteps().size());

        Step level2ForEach = level1If.getSubsteps().get(2);
        assertEquals("FOR EACH egzemplarz:", level2ForEach.getText());
        assertTrue(level2ForEach.hasSubsteps());
        assertEquals(4, level2ForEach.getSubsteps().size());
        assertEquals(
                "Bibliotekarz wybiera opcję dodania egzemplarza",
                level2ForEach.getSubsteps().get(0).getText()
        );
        assertFalse(level2ForEach.getSubsteps().get(0).hasSubsteps());
    }

    @Test
    void shouldSupportArbitraryNestingDepth() {
        Step deepest = new Step("Level 5");
        Step level4 = new Step("Level 4");
        level4.addSubstep(deepest);
        Step level3 = new Step("Level 3");
        level3.addSubstep(level4);
        Step level2 = new Step("Level 2");
        level2.addSubstep(level3);
        Step level1 = new Step("Level 1");
        level1.addSubstep(level2);

        Scenario scenario = new Scenario();
        scenario.setTitle("Deep scenario");
        scenario.addStep(level1);

        Step current = scenario.getSteps().get(0);
        for (int depth = 1; depth < 5; depth++) {
            assertEquals("Level " + depth, current.getText());
            assertTrue(current.hasSubsteps());
            current = current.getSubsteps().get(0);
        }
        assertEquals("Level 5", current.getText());
        assertFalse(current.hasSubsteps());
    }

    @Test
    void shouldHandleNullListsAndRejectNullElements() {
        Scenario scenario = new Scenario("Empty", null, null, null);
        assertNotNull(scenario.getActors());
        assertTrue(scenario.getActors().isEmpty());
        assertNotNull(scenario.getSteps());
        assertTrue(scenario.getSteps().isEmpty());
        assertNull(scenario.getSystemActor());

        Step step = new Step("Single step", null);
        assertNotNull(step.getSubsteps());
        assertFalse(step.hasSubsteps());

        assertThrows(NullPointerException.class, () -> scenario.addActor(null));
        assertThrows(NullPointerException.class, () -> scenario.addStep(null));
        assertThrows(NullPointerException.class, () -> step.addSubstep(null));
    }

    @Test
    void shouldReturnUnmodifiableLists() {
        Scenario scenario = new Scenario();
        scenario.addActor(new Actor("User"));
        scenario.addStep(new Step("User clicks button"));

        assertThrows(UnsupportedOperationException.class,
                () -> scenario.getActors().add(new Actor("Other")));
        assertThrows(UnsupportedOperationException.class,
                () -> scenario.getSteps().add(new Step("Other step")));
        assertThrows(UnsupportedOperationException.class,
                () -> scenario.getSteps().get(0).getSubsteps().add(new Step("Substep")));
    }

    @Test
    void shouldSupportEqualityAndHashCode() {
        Actor a1 = new Actor("Bibliotekarz");
        Actor a2 = new Actor("Bibliotekarz");
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        Step s1 = new Step("Krok 1", Collections.singletonList(new Step("Podkrok 1.1")));
        Step s2 = new Step("Krok 1", Collections.singletonList(new Step("Podkrok 1.1")));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());

        Scenario sc1 = new Scenario("Tytuł", Collections.singletonList(a1), new Actor("System"), Collections.singletonList(s1));
        Scenario sc2 = new Scenario("Tytuł", Collections.singletonList(a2), new Actor("System"), Collections.singletonList(s2));
        assertEquals(sc1, sc2);
        assertEquals(sc1.hashCode(), sc2.hashCode());
    }
}
