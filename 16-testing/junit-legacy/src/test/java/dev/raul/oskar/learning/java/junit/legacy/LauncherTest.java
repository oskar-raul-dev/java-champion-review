package dev.raul.oskar.learning.java.junit.legacy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

/**
 * La arquitectura de JUnit 5 y 6: la <b>Platform</b> (el {@link Launcher}, que descubre y ejecuta) y los <b>engines</b>
 * que entienden cada estilo de prueba: Jupiter (5 y 6) y Vintage (3 y 4). Así conviven una suite legada y una nueva en
 * el mismo build, y así las ejecutan Surefire y los IDE.
 */
class LauncherTest {

    private static TestExecutionSummary run(Class<?> testClass, List<String> engines) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(testClass)).build();
        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener summary = new SummaryGeneratingListener();
        TestExecutionListener engineRecorder = new TestExecutionListener() {
            @Override
            public void executionFinished(TestIdentifier id, TestExecutionResult result) {
                if (id.getParentId().isEmpty()) {
                    engines.add(id.getUniqueId());
                }
            }
        };
        launcher.execute(request, summary, engineRecorder);
        return summary.getSummary();
    }

    @Test
    void vintageRunsJUnit4AndJupiterRunsTheMigratedSuite() {
        List<String> legacyEngines = new ArrayList<>();
        TestExecutionSummary legacy = run(CalculatorJUnit4Test.class, legacyEngines);
        List<String> modernEngines = new ArrayList<>();
        TestExecutionSummary modern = run(CalculatorJupiterTest.class, modernEngines);

        assertThat(legacy.getTestsSucceededCount()).isEqualTo(5);
        assertThat(legacy.getTestsFailedCount()).isZero();
        assertThat(legacyEngines).anyMatch(id -> id.contains("junit-vintage"));
        assertThat(modern.getTestsSucceededCount()).isEqualTo(5 + 6); // 5 pruebas + 6 casos parametrizados
        assertThat(modernEngines).anyMatch(id -> id.contains("junit-jupiter"));
    }

    @Test
    void junit3NamingConventionsSilentlySkipATypo() {
        TestExecutionSummary summary = run(CalculatorJUnit3Test.class, new ArrayList<>());
        assertThat(summary.getTestsFoundCount()).isEqualTo(2); // totalWithDiscountTypo no se descubre
        assertThat(summary.getTestsFailedCount()).isZero();
    }

    @Test
    void aCustomRuleSawEveryJUnit4Test() {
        run(CalculatorJUnit4Test.class, new ArrayList<>());
        assertThat(TimingRule.TIMINGS).anyMatch(t -> t.startsWith("totalWithBulkDiscount "));
    }
}
