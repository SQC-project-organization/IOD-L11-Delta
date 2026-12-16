package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.regex.Pattern;

/**
 * Visitor that counts steps starting with scenario keywords
 * ({@code IF}, {@code ELSE}, {@code FOR EACH}) across all nesting levels.
 */
public class KeywordCountVisitor implements ScenarioVisitor {

    /**
     * Logger used to trace keyword counting execution.
     */
    private static final Logger logger = LoggerFactory.getLogger(KeywordCountVisitor.class);

    /**
     * Pattern matching steps starting with IF, ELSE, or FOR EACH.
     */
    private static final Pattern KEYWORD_PATTERN =
            Pattern.compile("^(IF|ELSE|FOR\\s+EACH)(\\b|:).*", Pattern.CASE_INSENSITIVE);

    /**
     * Total number of steps starting with a keyword.
     */
    private int keywordCount;

    /**
     * Creates a new visitor with the keyword counter initialized to zero.
     */
    public KeywordCountVisitor() {
        this.keywordCount = 0;
    }

    /**
     * Resets the counter before traversing the given scenario.
     *
     * @param scenario the scenario being visited
     */
    @Override
    public void visit(Scenario scenario) {
        this.keywordCount = 0;
        logger.info("Starting keyword count for scenario '{}'", scenario.getTitle());
    }

    /**
     * Checks whether the visited step starts with a keyword and increments the counter if so.
     *
     * @param step the step being visited
     */
        @Override
    public void visit(Step step) {
        String text = step.getText();
        if (text != null && KEYWORD_PATTERN.matcher(text.trim()).matches()) {
            this.keywordCount++;
            logger.debug("Matched keyword in step (total={}): '{}'", keywordCount, text);
        } else {
            logger.debug("Step does not start with keyword: '{}'", text);
        }
    }


    

    /**
     * Returns the total number of steps starting with a keyword.
     *
     * @return total keyword step count
     */
    public int getKeywordCount() {
        return keywordCount;
    }
}