package pl.put.poznan.sqc.visitor;

import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

/**
 * Visitor interface for traversing and analyzing a {@link Scenario}
 * and its hierarchical {@link Step} structure.
 */
public interface ScenarioVisitor {

    /**
     * Visits a scenario element.
     *
     * @param scenario the scenario being visited
     */
    void visit(Scenario scenario);

    /**
     * Visits a single step element.
     *
     * @param step the step being visited
     */
    void visit(Step step);
}
