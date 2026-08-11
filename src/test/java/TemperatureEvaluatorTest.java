import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
class TemperatureEvaluatorTest {
    private final TemperatureEvaluator evaluator = new TemperatureEvaluator();
    @Test
    @DisplayName("일반적인 정상 값")
    void temperature50ShouldBeNormal() {
        assertEquals(
                SystemStatus.NORMAL,
                evaluator.evaluate(50.0)
        );
    }

    @Test
    @DisplayName("60°C 직전")
    void temperature59ten9ShouldBeNormal() {
        assertEquals(
                SystemStatus.NORMAL,
                evaluator.evaluate(59.9)
        );
    }

    @Test
    @DisplayName("WARNING 시작 경계")
    void temperature60ShouldBeWarning() {
        assertEquals(
                SystemStatus.WARNING,
                evaluator.evaluate(60.0)
        );
    }

    @Test
    @DisplayName("일반적인 경고 값")
    void temperature70ShouldBeWarning() {
        assertEquals(
                SystemStatus.WARNING,
                evaluator.evaluate(70.0)
        );
    }

    @Test
    @DisplayName("80°C 직전")
    void temperature79ten9ShouldBeWarning() {
        assertEquals(
                SystemStatus.WARNING,
                evaluator.evaluate(79.9)
        );
    }

    @Test
    @DisplayName("CRITICAL 시작 경계")
    void temperature80ShouldBeCritical() {
        assertEquals(
                SystemStatus.CRITICAL,
                evaluator.evaluate(80.0)
        );
    }

    @Test
    @DisplayName("일반적인 위험 값")
    void temperature90ShouldBeCritical() {
        assertEquals(
                SystemStatus.CRITICAL,
                evaluator.evaluate(90.0)
        );
    }


}