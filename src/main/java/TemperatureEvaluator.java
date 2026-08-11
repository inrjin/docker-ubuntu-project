public class TemperatureEvaluator {
    public SystemStatus evaluate(double temperature) {
        if (temperature >= 80) {
            return SystemStatus.CRITICAL;
        }

        if (temperature >= 60) {
            return SystemStatus.WARNING;
        }

        return SystemStatus.NORMAL;
    }
}
