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
import org.springframework.web.bind.annotation.RequestParam;
import pl.put.poznan.sqc.logic.ScenarioParser;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.visitor.KeywordCountVisitor;
import pl.put.poznan.sqc.visitor.LevelLimitVisitor;
import pl.put.poznan.sqc.visitor.NumberedTextVisitor;
import pl.put.poznan.sqc.visitor.StepCountVisitor;
import pl.put.poznan.sqc.visitor.StepsWithoutActorVisitor;

import java.util.Collections;
import java.util.List;
import java.util.Map;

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

    /**
     * Counts all steps in the given scenario, including nested substeps.
     *
     * @param scenarioJson raw JSON representation of a scenario
     * @return HTTP 200 with JSON containing {@code stepCount}
     * @throws JsonProcessingException if the request body is not valid scenario JSON
     */
    @PostMapping(value = "/step-count", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Integer>> countSteps(@RequestBody(required = false) String scenarioJson)
            throws JsonProcessingException {
        logger.info("POST /api/scenarios/step-count");
        Scenario scenario = scenarioParser.parse(scenarioJson);
        StepCountVisitor visitor = new StepCountVisitor();
        scenario.accept(visitor);
        logger.debug("Computed stepCount={} for scenario '{}'", visitor.getStepCount(), scenario.getTitle());
        return ResponseEntity.ok(Collections.singletonMap("stepCount", visitor.getStepCount()));
    }

    /**
     * Counts steps starting with keywords (IF, ELSE, FOR EACH) in the given scenario.
     *
     * @param scenarioJson raw JSON representation of a scenario
     * @return HTTP 200 with JSON containing {@code keywordCount}
     * @throws JsonProcessingException if the request body is not valid scenario JSON
     */
    @PostMapping(value = "/keyword-count", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Integer>> countKeywords(@RequestBody(required = false) String scenarioJson)
            throws JsonProcessingException {
        logger.info("POST /api/scenarios/keyword-count");
        Scenario scenario = scenarioParser.parse(scenarioJson);
        KeywordCountVisitor visitor = new KeywordCountVisitor();
        scenario.accept(visitor);
        logger.debug("Computed keywordCount={} for scenario '{}'", visitor.getKeywordCount(), scenario.getTitle());
        return ResponseEntity.ok(Collections.singletonMap("keywordCount", visitor.getKeywordCount()));
    }

    /**
     * Returns a copy of the given scenario truncated to the specified nesting level.
     *
     * @param scenarioJson raw JSON representation of a scenario
     * @param level        maximum nesting level to retain (must be {@code >= 1})
     * @return HTTP 200 with the truncated {@link Scenario} as JSON, or HTTP 400 if {@code level < 1}
     * @throws JsonProcessingException if the request body is not valid scenario JSON
     */
    @PostMapping(value = "/limit-level", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Scenario> limitLevel(
            @RequestBody(required = false) String scenarioJson,
            @RequestParam("level") int level) throws JsonProcessingException {
        logger.info("POST /api/scenarios/limit-level?level={}", level);
        if (level < 1) {
            logger.debug("Rejected limit-level request with invalid level={}", level);
            return ResponseEntity.badRequest().build();
        }
        Scenario scenario = scenarioParser.parse(scenarioJson);
        LevelLimitVisitor visitor = new LevelLimitVisitor(level);
        scenario.accept(visitor);
        logger.debug("Limited scenario '{}' to level={}", scenario.getTitle(), level);
        return ResponseEntity.ok(visitor.getLimitedScenario());
    }

    /**
     * Returns the texts of all steps that do not start with any actor name.
     * Leading control keywords (IF, ELSE, FOR EACH) are ignored during the check.
     *
     * @param scenarioJson raw JSON representation of a scenario
     * @return HTTP 200 with JSON containing a {@code steps} list of offending step texts
     * @throws JsonProcessingException if the request body is not valid scenario JSON
     */
    @PostMapping(value = "/steps-without-actor", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, List<String>>> stepsWithoutActor(
            @RequestBody(required = false) String scenarioJson) throws JsonProcessingException {
        logger.info("POST /api/scenarios/steps-without-actor");
        Scenario scenario = scenarioParser.parse(scenarioJson);
        StepsWithoutActorVisitor visitor = new StepsWithoutActorVisitor();
        scenario.accept(visitor);
        logger.debug("Found {} steps without actor in scenario '{}'", visitor.getStepsWithoutActor().size(), scenario.getTitle());
        return ResponseEntity.ok(Collections.singletonMap("steps", visitor.getStepsWithoutActor()));
    }

    /**
     * Returns the given scenario rendered as plain text with hierarchical
     * numbering of steps and substeps.
     *
     * @param scenarioJson raw JSON representation of a scenario
     * @return HTTP 200 with JSON containing a {@code text} field with the numbered scenario
     * @throws JsonProcessingException if the request body is not valid scenario JSON
     */
    @PostMapping(value = "/numbered-text", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> numberedText(
            @RequestBody(required = false) String scenarioJson) throws JsonProcessingException {
        logger.info("POST /api/scenarios/numbered-text");
        Scenario scenario = scenarioParser.parse(scenarioJson);
        NumberedTextVisitor visitor = new NumberedTextVisitor();
        scenario.accept(visitor);
        logger.debug("Generated numbered text ({} chars) for scenario '{}'", visitor.getNumberedText().length(), scenario.getTitle());
        return ResponseEntity.ok(Collections.singletonMap("text", visitor.getNumberedText()));
    }
}
