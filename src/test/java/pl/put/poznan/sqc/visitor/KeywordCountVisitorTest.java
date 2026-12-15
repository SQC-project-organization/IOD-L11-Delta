package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KeywordCountVisitorTest {

    @Test
    void scenarioWithoutKeywordsReturnsZero() {
        Scenario scenario = new Scenario(
                "No keywords",
                Collections.singletonList(new Actor("User")),
                new Actor("System"),
                Arrays.asList(new Step("User opens page"), new Step("System renders page"))
        );
        KeywordCountVisitor visitor = new KeywordCountVisitor();

        scenario.accept(visitor);

        assertEquals(0, visitor.getKeywordCount());
    }

    @Test
    void countsAllKeywordsAcrossNestedLevels() {
        Step forEachStep = new Step("FOR EACH item:", Collections.singletonList(new Step("System processes item")));
        Step ifStep = new Step("IF: User selects items", Collections.singletonList(forEachStep));
        Step elseStep = new Step("ELSE: System skips", Collections.singletonList(new Step("System logs skip")));
        Scenario scenario = new Scenario(
                "Keywords",
                Collections.singletonList(new Actor("User")),
                new Actor("System"),
                Arrays.asList(new Step("User starts"), ifStep, elseStep)
        );
        KeywordCountVisitor visitor = new KeywordCountVisitor();

        scenario.accept(visitor);

        assertEquals(3, visitor.getKeywordCount());
    }
}