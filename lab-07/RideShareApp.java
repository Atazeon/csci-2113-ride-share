import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

public class RideShareApp {
    private final RideShare rideShare;
    private final MainWindow window;

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java RideShareApp <zones.csv>");
            return;
        }
        Graph graph;
        try {
            graph = GraphLoader.load(Path.of(args[0]));
        } catch (IOException | InvalidPathException e) {
            System.out.println("Could not read file: " + e);
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Bad zone file: " + e.getMessage());
            return;
        }
        RideShare rideShare = new RideShare(graph);
        SwingUtilities.invokeLater(() -> new RideShareApp(rideShare));
    }

    public RideShareApp(RideShare rideShare) {
        this.rideShare = rideShare;
        window = new MainWindow(rideShare);
        window.onSignUpRider(event -> {
            this.rideShare.signUpRider(window.getRiderFormName());
            window.showRideShare(this.rideShare);
            window.clearRiderForm();
        });
        window.onSignUpDriver(event -> {
            try {
                int seats = Integer.parseInt(window.getDriverFormSeats());
                this.rideShare.signUpDriver(window.getDriverFormName(), window.getDriverFormZone(),
                        window.getDriverFormPlate(), seats, window.isDriverFormLuxuryChecked());
                window.showRideShare(this.rideShare);
                window.clearDriverForm();
            } catch (NumberFormatException e) {
                window.showError("Seats must be a whole number.");
            } catch (IllegalArgumentException e) {
                window.showError(e.getMessage());
            }
        });
        window.showRideShare(rideShare);
    }
}
