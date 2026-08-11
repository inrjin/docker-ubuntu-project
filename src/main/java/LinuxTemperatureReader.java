import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
public class LinuxTemperatureReader
        implements TemperatureReader {
    private final Path temperaturePath;
    public LinuxTemperatureReader(String path) {
        this.temperaturePath = Path.of(path);
    }
    @Override
    public double read() {
        try {
            String value =
                    Files.readString(temperaturePath)
                            .trim();
            double milliCelsius =
                    Double.parseDouble(value);
            return milliCelsius / 1000.0;
        } catch (IOException e) {
            throw new IllegalStateException(
                    "CPU temperature could not be read.",
                    e
            );
        }
    }
}