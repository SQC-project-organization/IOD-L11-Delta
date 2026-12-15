package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumberedTextVisitorTest {

    @Test
    void generatesFullNumberedTextForNestedScenario() {
        Step forEach = new Step("FOR EACH copy:", Arrays.asList(
                new Step("Librarian enters data"),
                new Step("System saves copy")
        ));
        Step ifStep = new Step("IF: Librarian adds copies", Arrays.asList(
                new Step("Librarian defines copies"),
                forEach
        ));
        Scenario scenario = new Scenario(
                "Adding a book",
                Collections.singletonList(new Actor("Librarian")),
                new Actor("System"),
                Arrays.asList(
                        new Step("Librarian selects option"),
                        new Step("Form is displayed"),
                        ifStep,
                        new Step("Librarian confirms")
                )
        );
        NumberedTextVisitor visitor = new NumberedTextVisitor();

        scenario.accept(visitor);

        String expected = ""
                + "1. Librarian selects option\n"
                + "2. Form is displayed\n"
                + "3. IF: Librarian adds copies\n"
                + "    3.1. Librarian defines copies\n"
                + "    3.2. FOR EACH copy:\n"
                + "        3.2.1. Librarian enters data\n"
                + "        3.2.2. System saves copy\n"
                + "4. Librarian confirms";
        assertEquals(expected, visitor.getNumberedText());
    }

    @Test
    void generatesTextForFlatScenario() {
        Scenario scenario = new Scenario(
                "Flat",
                Collections.singletonList(new Actor("User")),
                new Actor("System"),
                Arrays.asList(new Step("User logs in"), new Step("System validates"))
        );
        NumberedTextVisitor visitor = new NumberedTextVisitor();

        scenario.accept(visitor);

        assertEquals("1. User logs in\n2. System validates", visitor.getNumberedText());
    }

    @Test
    void emptyScenarioProducesEmptyText() {
        Scenario scenario = new Scenario(
                "Empty",
                Collections.emptyList(),
                new Actor("System"),
                Collections.emptyList()
        );
        NumberedTextVisitor visitor = new NumberedTextVisitor();

        scenario.accept(visitor);

        assertEquals("", visitor.getNumberedText());
    }

    @Test
    void visitorResetsOutputBetweenScenarios() {
        NumberedTextVisitor visitor = new NumberedTextVisitor();
        Scenario first = new Scenario("First", Collections.emptyList(), null,
                Collections.singletonList(new Step("First step")));
        Scenario second = new Scenario("Second", Collections.emptyList(), null,
                Collections.singletonList(new Step("Second step")));

        first.accept(visitor);
        second.accept(visitor);

        assertEquals("1. Second step", visitor.getNumberedText());
    }
}
