package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

/**
 * Visitor that counts all steps in a {@link Scenario}, including all
 * direct and indirect nested substeps.
 */
public class StepCountVisitor implements ScenarioVisitor {

    /**
     * Logger used to trace step counting execution.
     */
    private static final Logger logger = LoggerFactory.getLogger(StepCountVisitor.class);

    /**
     * Total number of steps counted during traversal.
     */
    private int stepCount;

    /**
     * Creates a new visitor with the step counter initialized to zero.
     */
    public StepCountVisitor() {
        this.stepCount = 0;
    }

    /**
     * Resets the counter before traversing the given scenario.
     *
     * @param scenario the scenario being visited
     */
    @Override
    public void visit(Scenario scenario) {
        this.stepCount = 0;
        logger.info("Starting step count for scenario '{}'", scenario.getTitle());
    }

    /**
     * Increments the step counter for each visited step.
     *
     * @param step the step being visited
     */
    @Override
    public void visit(Step step) {
        this.stepCount++;
        logger.debug("Counted step #{}: '{}'", stepCount, step.getText());
    }

    /**
     * Returns the total number of steps counted.
     *
     * @return total step count
     */
    public int getStepCount() {
        return stepCount;
    }
}