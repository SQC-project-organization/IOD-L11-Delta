package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Visitor that collects steps which do not start with the name of any actor
 * defined in the scenario (external actors or the system actor).
 * Leading control keywords ({@code IF}, {@code ELSE}, {@code FOR EACH})
 * are ignored when checking the beginning of a step.
 */
public class StepsWithoutActorVisitor implements ScenarioVisitor {

    /**
     * Logger used to trace validation execution.
     */
    private static final Logger logger = LoggerFactory.getLogger(StepsWithoutActorVisitor.class);

    /**
     * Pattern matching a leading control keyword together with an optional
     * trailing colon and whitespace.
     */
    private static final Pattern LEADING_KEYWORD_PATTERN =
            Pattern.compile("^(IF|ELSE|FOR\\s+EACH)(?:\\s*:\\s*|\\s+)", Pattern.CASE_INSENSITIVE);

    /**
     * Names of all actors valid for the currently visited scenario.
     */
    private List<String> actorNames;

    /**
     * Texts of steps that do not start with an actor name, in traversal order.
     */
    private final List<String> stepsWithoutActor;

    /**
     * Creates a new visitor with an empty result list.
     */
    public StepsWithoutActorVisitor() {
        this.actorNames = Collections.emptyList();
        this.stepsWithoutActor = new ArrayList<>();
    }

    /**
     * Collects actor names from the given scenario and resets the result list.
     *
     * @param scenario the scenario being visited
     */
    @Override
    public void visit(Scenario scenario) {
        logger.info("Starting actor check for scenario '{}'", scenario.getTitle());
        this.actorNames = new ArrayList<>();
        for (Actor actor : scenario.getActors()) {
            if (actor != null && actor.getName() != null && !actor.getName().isBlank()) {
                this.actorNames.add(actor.getName().trim());
            }
        }
        Actor systemActor = scenario.getSystemActor();
        if (systemActor != null && systemActor.getName() != null && !systemActor.getName().isBlank()) {
            this.actorNames.add(systemActor.getName().trim());
        }
        this.stepsWithoutActor.clear();
    }

    /**
     * Checks whether the visited step starts with an actor name after skipping
     * any leading control keyword and records it if it does not.
     *
     * @param step the step being visited
     */
    @Override
    public void visit(Step step) {
        String text = step.getText();
        if (!startsWithActor(text)) {
            this.stepsWithoutActor.add(text);
            logger.debug("Step without actor: '{}'", text);
        }
    }

    /**
     * Checks whether the given step text starts with one of the scenario actors,
     * ignoring leading control keywords.
     *
     * @param text step text to check
     * @return {@code true} if the step starts with an actor name, {@code false} otherwise
     */
    private boolean startsWithActor(String text) {
        if (text == null) {
            return false;
        }
        String candidate = stripLeadingKeyword(text.trim());
        for (String actorName : actorNames) {
            if (startsWithName(candidate, actorName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes a leading control keyword (IF, ELSE, FOR EACH) with its optional
     * colon and following whitespace.
     *
     * @param text trimmed step text
     * @return step text without the leading keyword
     */
    private String stripLeadingKeyword(String text) {
        Matcher matcher = LEADING_KEYWORD_PATTERN.matcher(text);
        if (matcher.find()) {
            return text.substring(matcher.end()).trim();
        }
        return text;
    }

    /**
     * Checks whether {@code text} begins with {@code name} followed by a word boundary.
     *
     * @param text step text to inspect
     * @param name actor name to look for
     * @return {@code true} if the text starts with the given actor name
     */
    private boolean startsWithName(String text, String name) {
        if (!text.startsWith(name)) {
            return false;
        }
        if (text.length() == name.length()) {
            return true;
        }
        char next = text.charAt(name.length());
        return !Character.isLetterOrDigit(next) && next != '_';
    }

    /**
     * Returns an unmodifiable list of step texts that do not start with any actor name.
     *
     * @return list of offending step texts
     */
    public List<String> getStepsWithoutActor() {
        return Collections.unmodifiableList(stepsWithoutActor);
    }
}
