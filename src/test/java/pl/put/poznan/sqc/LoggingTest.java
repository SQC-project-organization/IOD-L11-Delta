package pl.put.poznan.sqc;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Actor;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;
import pl.put.poznan.sqc.rest.ScenarioController;
import pl.put.poznan.sqc.visitor.KeywordCountVisitor;
import pl.put.poznan.sqc.visitor.LevelLimitVisitor;
import pl.put.poznan.sqc.visitor.NumberedTextVisitor;
import pl.put.poznan.sqc.visitor.ScenarioVisitor;
import pl.put.poznan.sqc.visitor.StepCountVisitor;
import pl.put.poznan.sqc.visitor.StepsWithoutActorVisitor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that SLF4J INFO and DEBUG logs are emitted by {@link ScenarioController}
 * and all {@link ScenarioVisitor} implementations.
 */
class LoggingTest {

    private static final String SAMPLE_JSON =
            "{"
            + "\"title\":\"Dodanie książki\","
            + "\"actors\":[\"Bibliotekarz\"],"
            + "\"systemActor\":\"System\","
            + "\"steps\":["
            + "  {\"text\":\"Bibliotekarz wybiera opcję\"},"
            + "  {\"text\":\"Wyświetla się formularz\"},"
            + "  {\"text\":\"IF: Bibliotekarz dodaje egzemplarze\",\"substeps\":["
            + "    {\"text\":\"System zapisuje egzemplarz\"}"
            + "  ]}"
            + "]"
            + "}";

    private Scenario buildSampleScenario() {
        return new Scenario(
                "Dodanie książki",
                Collections.singletonList(new Actor("Bibliotekarz")),
                new Actor("System"),
                Arrays.asList(
                        new Step("Bibliotekarz wybiera opcję"),
                        new Step("Wyświetla się formularz"),
                        new Step("IF: Bibliotekarz dodaje egzemplarze",
                                Collections.singletonList(new Step("System zapisuje egzemplarz")))
                )
        );
    }

    @Test
    void controllerShouldEmitInfoAndDebugLogs() throws Exception {
        List<ILoggingEvent> events = captureLogs(ScenarioController.class, () -> {
            ScenarioController controller = new ScenarioController(new ObjectMapper());
            controller.processScenario(SAMPLE_JSON);
            controller.countSteps(SAMPLE_JSON);
            controller.countKeywords(SAMPLE_JSON);
            controller.limitLevel(SAMPLE_JSON, 1);
            controller.stepsWithoutActor(SAMPLE_JSON);
            controller.numberedText(SAMPLE_JSON);
        });

        assertHasLevel(events, Level.INFO, ScenarioController.class);
        assertHasLevel(events, Level.DEBUG, ScenarioController.class);
    }

    @Test
    void allVisitorsShouldEmitInfoAndDebugLogs() throws Exception {
        Scenario scenario = buildSampleScenario();
        List<ScenarioVisitor> visitors = Arrays.asList(
                new StepCountVisitor(),
                new KeywordCountVisitor(),
                new StepsWithoutActorVisitor(),
                new NumberedTextVisitor(),
                new LevelLimitVisitor(1)
        );

        for (ScenarioVisitor visitor : visitors) {
            List<ILoggingEvent> events = captureLogs(visitor.getClass(), () -> scenario.accept(visitor));
            assertHasLevel(events, Level.INFO, visitor.getClass());
            assertHasLevel(events, Level.DEBUG, visitor.getClass());
        }
    }

    private List<ILoggingEvent> captureLogs(Class<?> loggerClass, ThrowingRunnable action) throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger(loggerClass);
        Level previousLevel = logger.getLevel();
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        logger.setLevel(Level.DEBUG);
        try {
            action.run();
            return appender.list;
        } finally {
            logger.detachAppender(appender);
            logger.setLevel(previousLevel);
        }
    }

    private void assertHasLevel(List<ILoggingEvent> events, Level level, Class<?> source) {
        boolean found = events.stream().anyMatch(e -> e.getLevel() == level);
        assertTrue(found, "Expected at least one " + level + " log from " + source.getSimpleName());
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
