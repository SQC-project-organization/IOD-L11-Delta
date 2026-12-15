package pl.put.poznan.sqc.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.put.poznan.sqc.model.Scenario;

import java.util.Objects;

/**
 * Parses scenario definitions from JSON into {@link Scenario} domain objects
 * and serializes {@link Scenario} objects back to JSON using Jackson.
 */
public class ScenarioParser {

    /**
     * Jackson ObjectMapper used for JSON serialization and deserialization.
     */
    private final ObjectMapper objectMapper;

    /**
     * Creates a parser using a default Jackson {@link ObjectMapper}.
     */
    public ScenarioParser() {
        this(new ObjectMapper());
    }

    /**
     * Creates a parser using the provided Jackson {@link ObjectMapper}.
     *
     * @param objectMapper configured Jackson ObjectMapper (must not be {@code null})
     */
    public ScenarioParser(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper must not be null");
    }

    /**
     * Deserializes a JSON string into a {@link Scenario} object.
     *
     * @param json JSON representation of a scenario
     * @return parsed {@link Scenario} instance
     * @throws IllegalArgumentException if {@code json} is {@code null} or blank
     * @throws JsonProcessingException  if {@code json} is malformed or does not match the scenario schema
     */
    public Scenario parse(String json) throws JsonProcessingException {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Scenario JSON must not be null or blank");
        }
        return objectMapper.readValue(json, Scenario.class);
    }

    /**
     * Serializes a {@link Scenario} object into a JSON string.
     *
     * @param scenario scenario to serialize (must not be {@code null})
     * @return JSON representation of the scenario
     * @throws JsonProcessingException if serialization fails
     */
    public String toJson(Scenario scenario) throws JsonProcessingException {
        Objects.requireNonNull(scenario, "Scenario must not be null");
        return objectMapper.writeValueAsString(scenario);
    }
}
