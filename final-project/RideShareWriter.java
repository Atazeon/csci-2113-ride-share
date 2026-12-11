import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

//converts driver and rider data to text and writes it to files
public class RideShareWriter {
    //returns one comma separated line for each drivers id, name, zone, plate, seats, and luxury status
    public static List<String> driverLines(List<Driver> drivers) {
        List<String> lines = new ArrayList<>();
        for (Driver driver : drivers) {
            Vehicle vehicle = driver.getVehicle();
            lines.add(driver.getId() + "," + driver.getName() + "," + driver.getZone()
                    + "," + vehicle.getPlate() + "," + vehicle.getSeats() + "," + vehicle.isLuxury());
        }
        return lines;
    }

    //returns one comma separated line for each riders id and name
    public static List<String> riderLines(List<Rider> riders) {
        List<String> lines = new ArrayList<>();
        for (Rider rider : riders) {
            lines.add(rider.getId() + "," + rider.getName());
        }
        return lines;
    }

    //submits a background task that replaces the file contents and returns a Future for the number of lines written
    public static Future<Integer> write(ExecutorService pool, Path file, List<String> lines) {
        return pool.submit(() -> {
            Files.write(file, lines);
            return lines.size();
        });
    }
}
