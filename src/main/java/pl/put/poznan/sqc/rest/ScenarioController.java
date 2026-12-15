package pl.put.poznan.sqc.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.sqc.logic.ScenarioParser;
import pl.put.poznan.sqc.model.Scenario;

/**
 * REST controller exposing Scenario Quality Checker (SQC) endpoints
 * under a common {@code /api/scenarios} prefix.
 */
@RestController
@RequestMapping(value = "/api/scenarios", produces = MediaType.APPLICATION_JSON_VALUE)
public class ScenarioController {

    private static final Logger logger = LoggerFactory.getLogger(ScenarioController.class);

    private final ScenarioParser scenarioParser;

    /**
     * Creates the controller using Spring Boot's configured Jackson {@link ObjectMapper}.
     *
     * @param objectMapper Jackson ObjectMapper injected by Spring
     */
    @Autowired
    public ScenarioController(ObjectMapper objectMapper) {
        this(new ScenarioParser(objectMapper));
    }

    /**
     * Creates the controller with a custom {@link ScenarioParser} instance.
     *
     * @param scenarioParser parser used to deserialize scenario JSON
     */
    public ScenarioController(ScenarioParser scenarioParser) {
        this.scenarioParser = scenarioParser;
    }

    /**
     * Accepts a scenario definition in JSON format, parses it into the domain model,
     * and returns the resulting scenario as JSON.
     *
     * @param scenarioJson raw JSON representation of a scenario
     * @return HTTP 200 with the parsed {@link Scenario} as JSON
     * @throws JsonProcessingException if the request body is not valid scenario JSON
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Scenario> processScenario(@RequestBody(required = false) String scenarioJson)
            throws JsonProcessingException {
        logger.debug("Received scenario JSON request");
        Scenario scenario = scenarioParser.parse(scenarioJson);
        logger.debug("Parsed scenario '{}'", scenario.getTitle());
        return ResponseEntity.ok(scenario);
    }
}
