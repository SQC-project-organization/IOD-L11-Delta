package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.ArrayList;
import java.util.List;

/**
 * Visitor that produces a copy of a {@link Scenario} truncated to a specified
 * maximum nesting level (1 = top-level steps only, 2 = top-level and direct substeps, etc.).
 */
public class LevelLimitVisitor implements ScenarioVisitor {

    /**
     * Logger used to trace level-limiting execution.
     */
    private static final Logger logger = LoggerFactory.getLogger(LevelLimitVisitor.class);

    /**
     * Maximum nesting level to retain (must be at least 1).
     */
    private final int maxLevel;

    /**
     * Resulting scenario truncated to {@link #maxLevel}.
     */
    private Scenario limitedScenario;

    /**
     * Creates a new visitor with the given maximum nesting level.
     *
     * @param maxLevel maximum level to keep (must be {@code >= 1})
     * @throws IllegalArgumentException if {@code maxLevel < 1}
     */
    public LevelLimitVisitor(int maxLevel) {
        if (maxLevel < 1) {
            throw new IllegalArgumentException("Max level must be at least 1");
        }
        this.maxLevel = maxLevel;
    }

    /**
     * Builds a deep copy of the scenario containing steps only up to {@link #maxLevel}.
     *
     * @param scenario the scenario being visited
     */
    @Override
    public void visit(Scenario scenario) {
        logger.info("Limiting scenario '{}' to level {}", scenario.getTitle(), maxLevel);
        List<Step> filteredSteps = copyStepsToLevel(scenario.getSteps(), 1);
        this.limitedScenario = new Scenario(
                scenario.getTitle(),
                scenario.getActors(),
                scenario.getSystemActor(),
                filteredSteps
        );
    }

    /**
     * No-op step callback; step hierarchy truncation is performed in {@link #visit(Scenario)}.
     *
     * @param step the step being visited
     */
    @Override
    public void visit(Step step) {
        logger.debug("Visited step '{}' during level-limit traversal", step.getText());
    }

    /**
     * Recursively copies steps while the current depth does not exceed {@link #maxLevel}.
     *
     * @param steps        list of steps at the current depth
     * @param currentLevel current nesting depth (1-based)
     * @return copied list of steps truncated at {@link #maxLevel}
     */
        private List<Step> copyStepsToLevel(List<Step> steps, int currentLevel) {
        List<Step> result = new ArrayList<>();
        for (Step step : steps) {
            List<Step> substeps;
            if (currentLevel < maxLevel) {
                substeps = copyStepsToLevel(step.getSubsteps(), currentLevel + 1);
            } else {
                if (step.hasSubsteps()) {
                    logger.debug("Truncating {} substeps of '{}' at max level {}",
                            step.getSubsteps().size(), step.getText(), maxLevel);
                }
                substeps = new ArrayList<>();
            }
            result.add(new Step(step.getText(), substeps));
        }
        return result;
    }


    /**
     * Returns the resulting scenario limited to the configured level.
     *
     * @return truncated scenario
     */
    public Scenario getLimitedScenario() {
        return limitedScenario;
    }
}