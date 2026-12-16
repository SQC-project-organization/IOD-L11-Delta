package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.List;

/**
 * Visitor that renders a {@link Scenario} as plain text with hierarchical
 * step numbering. Top-level steps are numbered starting from 1 (for example
 * {@code 1.}, {@code 2.}), while substeps inherit their parent number as a
 * prefix (for example {@code 4.1.}, {@code 4.3.2.}). Each nesting level is
 * indented by four spaces.
 */
public class NumberedTextVisitor implements ScenarioVisitor {

    /**
     * Logger used to trace text generation execution.
     */
    private static final Logger logger = LoggerFactory.getLogger(NumberedTextVisitor.class);

    /**
     * Number of spaces used to indent each nesting level.
     */
    private static final String INDENT = "    ";

    /**
     * Generated numbered text of the visited scenario.
     */
    private final StringBuilder text;

    /**
     * Creates a new visitor with an empty output buffer.
     */
    public NumberedTextVisitor() {
        this.text = new StringBuilder();
    }

    /**
     * Generates numbered text for the given scenario, resetting any previous output.
     *
     * @param scenario the scenario being visited
     */
    @Override
    public void visit(Scenario scenario) {
        logger.info("Generating numbered text for scenario '{}'", scenario.getTitle());
        this.text.setLength(0);
        appendSteps(scenario.getSteps(), "", 1);
        if (this.text.length() > 0 && this.text.charAt(this.text.length() - 1) == '\n') {
            this.text.setLength(this.text.length() - 1);
        }
    }

    /**
     * No-op step callback; numbering is performed recursively in
     * {@link #visit(Scenario)} so that parent numbers are known.
     *
     * @param step the step being visited
     */
    @Override
    public void visit(Step step) {
        logger.debug("Visited step '{}' during numbered text traversal", step.getText());
    }

    /**
     * Appends the given steps and all their nested substeps with hierarchical numbers.
     *
     * @param steps        steps at the current nesting level
     * @param parentNumber number prefix of the parent step (empty for top level)
     * @param level        current nesting level (1-based)
     */
        private void appendSteps(List<Step> steps, String parentNumber, int level) {
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            String number = parentNumber.isEmpty()
                    ? String.valueOf(i + 1)
                    : parentNumber + "." + (i + 1);
            for (int indent = 1; indent < level; indent++) {
                text.append(INDENT);
            }
            text.append(number).append(". ");
            String stepText = step.getText();
            text.append(stepText != null ? stepText : "").append('\n');
            logger.debug("Numbered step {} (level {}): '{}'", number, level, stepText);
            appendSteps(step.getSubsteps(), number, level + 1);
        }
    }


    /**
     * Returns the generated numbered text of the scenario.
     *
     * @return scenario text with numbered steps
     */
    public String getNumberedText() {
        return text.toString();
    }
}
