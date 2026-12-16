package pl.put.poznan.sqc.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import pl.put.poznan.sqc.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a single step in a requirement scenario.
 * A step contains text and may contain nested substeps at arbitrary depth.
 */
public class Step {

    /**
     * Textual description of the step.
     */
    @JsonProperty("text")
    private String text;

    /**
     * Nested substeps belonging to this step.
     */
    @JsonProperty("substeps")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Step> substeps;

    /**
     * Default no-argument constructor required for deserialization.
     */
    public Step() {
        this.substeps = new ArrayList<>();
    }

    /**
     * Creates a step with the given text and no substeps.
     *
     * @param text textual description of the step
     */
    public Step(String text) {
        this.text = text;
        this.substeps = new ArrayList<>();
    }

    /**
     * Creates a step with the given text and list of substeps.
     *
     * @param text     textual description of the step
     * @param substeps list of nested substeps (may be {@code null})
     */
    public Step(String text, List<Step> substeps) {
        this.text = text;
        this.substeps = substeps != null ? new ArrayList<>(substeps) : new ArrayList<>();
    }

    /**
     * Returns the textual description of the step.
     *
     * @return step text
     */
    public String getText() {
        return text;
    }

    /**
     * Sets the textual description of the step.
     *
     * @param text step text
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * Returns an unmodifiable view of the nested substeps.
     *
     * @return unmodifiable list of substeps
     */
    public List<Step> getSubsteps() {
        return Collections.unmodifiableList(substeps);
    }

    /**
     * Replaces the list of nested substeps.
     *
     * @param substeps new list of substeps (if {@code null}, an empty list is used)
     */
    public void setSubsteps(List<Step> substeps) {
        this.substeps = substeps != null ? new ArrayList<>(substeps) : new ArrayList<>();
    }

    /**
     * Appends a substep to this step.
     *
     * @param substep substep to add (must not be {@code null})
     */
    public void addSubstep(Step substep) {
        Objects.requireNonNull(substep, "Substep must not be null");
        this.substeps.add(substep);
    }

    /**
     * Checks whether this step has any nested substeps.
     *
     * @return {@code true} if there is at least one substep, {@code false} otherwise
     */
    public boolean hasSubsteps() {
        return !substeps.isEmpty();
    }

    /**
     * Accepts a {@link ScenarioVisitor}, visiting this step first and then
     * recursively traversing all nested substeps.
     *
     * @param visitor visitor to accept (must not be {@code null})
     */
    public void accept(ScenarioVisitor visitor) {
        Objects.requireNonNull(visitor, "Visitor must not be null");
        visitor.visit(this);
        for (Step substep : substeps) {
            substep.accept(visitor);
        }
    }

    /**
     * Compares this step to another object by text and substeps.
     *
     * @param o object to compare with
     * @return {@code true} if the other object is an equal step
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Step)) {
            return false;
        }
        Step step = (Step) o;
        return Objects.equals(text, step.text) && Objects.equals(substeps, step.substeps);
    }

    /**
     * Returns a hash code based on step text and substeps.
     *
     * @return hash code of the step
     */
    @Override
    public int hashCode() {
        return Objects.hash(text, substeps);
    }

    /**
     * Returns a string representation of the step.
     *
     * @return string containing step text and substeps
     */
    @Override
    public String toString() {
        return "Step{text='" + text + "', substeps=" + substeps + "}";
    }
}
