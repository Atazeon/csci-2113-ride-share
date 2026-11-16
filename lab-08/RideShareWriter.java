import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class RideShareWriter {
    public static List<String> driverLines(List<Driver> drivers) {
        List<String> lines = new ArrayList<>();
        for (Driver driver : drivers) {
            Vehicle vehicle = driver.getVehicle();
            lines.add(driver.getId() + "," + driver.getName() + "," + driver.getZone()
                    + "," + vehicle.getPlate() + "," + vehicle.getSeats() + "," + vehicle.isLuxury());
        }
        return lines;
    }

    public static List<String> riderLines(List<Rider> riders) {
        List<String> lines = new ArrayList<>();
        for (Rider rider : riders) {
            lines.add(rider.getId() + "," + rider.getName());
        }
        return lines;
    }

    public static Future<Integer> write(ExecutorService pool, Path file, List<String> lines) {
        return pool.submit(() -> {
            Files.write(file, lines);
            return lines.size();
        });
    }
}
