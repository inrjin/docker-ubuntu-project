public class FixedTemperatureReader implements TemperatureReader{

    private final double temperature;
    public FixedTemperatureReader(double temperature) {
        this.temperature = temperature;
    }

    @Override
    public double read() {
        return temperature;
    }
}
