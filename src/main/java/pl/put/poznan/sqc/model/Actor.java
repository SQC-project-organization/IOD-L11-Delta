package pl.put.poznan.sqc.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

/**
 * Represents an actor participating in a requirement scenario
 * (either an external actor or the system actor).
 */
public class Actor {

    /**
     * Name of the actor.
     */
    private String name;

    /**
     * Default no-argument constructor required for deserialization.
     */
    public Actor() {
    }

    /**
     * Creates a new actor with the given name.
     *
     * @param name name of the actor
     */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public Actor(String name) {
        this.name = name;
    }

    /**
     * Returns the name of the actor.
     *
     * @return actor name
     */
    @JsonValue
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the actor.
     *
     * @param name actor name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Compares this actor to another object by actor name.
     *
     * @param o object to compare with
     * @return {@code true} if the other object is an actor with the same name
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Actor)) {
            return false;
        }
        Actor actor = (Actor) o;
        return Objects.equals(name, actor.name);
    }

    /**
     * Returns a hash code based on the actor name.
     *
     * @return hash code of the actor
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    /**
     * Returns a string representation of the actor.
     *
     * @return string containing the actor name
     */
    @Override
    public String toString() {
        return "Actor{name='" + name + "'}";
    }
}
