import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

//loads saved drivers and riders from files
public class RideShareReader {
    //loads drivers and then riders from the saved files and reports invalid data with the file name and line number
    public static void load(RideShare rideShare, Path driverFile, Path riderFile) throws IOException {
        List<String> driverLines = Files.readAllLines(driverFile);
        for (int i = 0; i < driverLines.size(); i++) {
            String line = driverLines.get(i);
            if (line.isBlank()) {
                continue;
            }
            String error = driverFile.getFileName() + ", line " + (i + 1);
            try {
                String[] parts = parts(line, 6);
                int id = Integer.parseInt(parts[0]);
                int seats = Integer.parseInt(parts[4]);
                if (!parts[5].equals("true") && !parts[5].equals("false")) {
                    throw new IllegalArgumentException(error);
                }
                rideShare.addDriver(id, parts[1], parts[2], parts[3], seats, parts[5].equals("true"));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(error);
            }
        }
        List<String> riderLines = Files.readAllLines(riderFile);
        for (int i = 0; i < riderLines.size(); i++) {
            String line = riderLines.get(i);
            if (line.isBlank()) {
                continue;
            }
            String error = riderFile.getFileName() + ", line " + (i + 1);
            try {
                String[] parts = parts(line, 2);
                rideShare.addRider(Integer.parseInt(parts[0]), parts[1]);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(error);
            }
        }
    }

    //splits a line at commas, trims each part, and checks the number of parts and that none are empty
    private static String[] parts(String line, int count) {
        String[] parts = line.split(",", -1);
        if (parts.length != count) {
            throw new IllegalArgumentException("Invalid field count");
        }
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
            if (parts[i].isEmpty()) {
                throw new IllegalArgumentException("Empty field");
            }
        }
        return parts;
    }
}
