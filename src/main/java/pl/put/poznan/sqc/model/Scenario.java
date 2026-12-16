package pl.put.poznan.sqc.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import pl.put.poznan.sqc.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a requirement scenario consisting of a title, external actors,
 * a system actor, and a hierarchical list of steps.
 */
public class Scenario {

    /**
     * Title of the scenario.
     */
    @JsonProperty("title")
    private String title;

    /**
     * List of external actors participating in the scenario.
     */
    @JsonProperty("actors")
    private List<Actor> actors;

    /**
     * System actor participating in the scenario.
     */
    @JsonProperty("systemActor")
    private Actor systemActor;

    /**
     * Top-level steps of the scenario.
     */
    @JsonProperty("steps")
    private List<Step> steps;

    /**
     * Default no-argument constructor required for deserialization.
     */
    public Scenario() {
        this.actors = new ArrayList<>();
        this.steps = new ArrayList<>();
    }

    /**
     * Creates a new scenario with all fields specified.
     *
     * @param title       title of the scenario
     * @param actors      list of external actors (may be {@code null})
     * @param systemActor system actor
     * @param steps       list of top-level steps (may be {@code null})
     */
    public Scenario(String title, List<Actor> actors, Actor systemActor, List<Step> steps) {
        this.title = title;
        this.actors = actors != null ? new ArrayList<>(actors) : new ArrayList<>();
        this.systemActor = systemActor;
        this.steps = steps != null ? new ArrayList<>(steps) : new ArrayList<>();
    }

    /**
     * Returns the title of the scenario.
     *
     * @return scenario title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of the scenario.
     *
     * @param title scenario title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns an unmodifiable view of the external actors list.
     *
     * @return unmodifiable list of external actors
     */
    public List<Actor> getActors() {
        return Collections.unmodifiableList(actors);
    }

    /**
     * Replaces the list of external actors.
     *
     * @param actors new list of external actors (if {@code null}, an empty list is used)
     */
    public void setActors(List<Actor> actors) {
        this.actors = actors != null ? new ArrayList<>(actors) : new ArrayList<>();
    }

    /**
     * Adds an external actor to the scenario.
     *
     * @param actor external actor to add (must not be {@code null})
     */
    public void addActor(Actor actor) {
        Objects.requireNonNull(actor, "Actor must not be null");
        this.actors.add(actor);
    }

    /**
     * Returns the system actor of the scenario.
     *
     * @return system actor
     */
    public Actor getSystemActor() {
        return systemActor;
    }

    /**
     * Sets the system actor of the scenario.
     *
     * @param systemActor system actor
     */
    public void setSystemActor(Actor systemActor) {
        this.systemActor = systemActor;
    }

    /**
     * Returns an unmodifiable view of the top-level steps.
     *
     * @return unmodifiable list of steps
     */
    public List<Step> getSteps() {
        return Collections.unmodifiableList(steps);
    }

    /**
     * Replaces the list of top-level steps.
     *
     * @param steps new list of steps (if {@code null}, an empty list is used)
     */
    public void setSteps(List<Step> steps) {
        this.steps = steps != null ? new ArrayList<>(steps) : new ArrayList<>();
    }

    /**
     * Appends a top-level step to the scenario.
     *
     * @param step step to add (must not be {@code null})
     */
    public void addStep(Step step) {
        Objects.requireNonNull(step, "Step must not be null");
        this.steps.add(step);
    }

    /**
     * Accepts a {@link ScenarioVisitor}, visiting this scenario first and then
     * recursively traversing all top-level steps and their substeps.
     *
     * @param visitor visitor to accept (must not be {@code null})
     */
    public void accept(ScenarioVisitor visitor) {
        Objects.requireNonNull(visitor, "Visitor must not be null");
        visitor.visit(this);
        for (Step step : steps) {
            step.accept(visitor);
        }
    }

    /**
     * Compares this scenario to another object by title, actors, system actor and steps.
     *
     * @param o object to compare with
     * @return {@code true} if the other object is an equal scenario
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Scenario)) {
            return false;
        }
        Scenario scenario = (Scenario) o;
        return Objects.equals(title, scenario.title)
                && Objects.equals(actors, scenario.actors)
                && Objects.equals(systemActor, scenario.systemActor)
                && Objects.equals(steps, scenario.steps);
    }

    /**
     * Returns a hash code based on all scenario fields.
     *
     * @return hash code of the scenario
     */
    @Override
    public int hashCode() {
        return Objects.hash(title, actors, systemActor, steps);
    }

    /**
     * Returns a string representation of the scenario.
     *
     * @return string containing title, actors, system actor and steps
     */
    @Override
    public String toString() {
        return "Scenario{title='" + title + "', actors=" + actors
                + ", systemActor=" + systemActor + ", steps=" + steps + "}";
    }
}
