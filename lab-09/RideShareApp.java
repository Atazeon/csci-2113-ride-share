import java.io.IOException;
import java.lang.IO;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

public class RideShareApp {
    private final RideShare rideShare;
    private final MainWindow window;
    private final ConnectedDrivers connected;

    public static void main(String[] args) {
        if (args.length != 1 && args.length != 3) {
            IO.println("Usage: java RideShareApp <zones.csv> [<drivers.csv> <riders.csv>]");
            System.exit(1);
            return;
        }
        Graph graph;
        try {
            graph = GraphLoader.load(Path.of(args[0]));
        } catch (IOException | InvalidPathException e) {
            IO.println("Could not read file: " + e);
            System.exit(1);
            return;
        } catch (IllegalArgumentException e) {
            IO.println("Bad zone file: " + e.getMessage());
            System.exit(1);
            return;
        }
        RideShare rideShare = new RideShare(graph);
        if (args.length == 3) {
            try {
                RideShareReader.load(rideShare, Path.of(args[1]), Path.of(args[2]));
            } catch (IOException | InvalidPathException e) {
                IO.println("Could not read file: " + e);
                System.exit(1);
                return;
            } catch (IllegalArgumentException e) {
                IO.println("Bad user file: " + e.getMessage());
                System.exit(1);
                return;
            }
        }
        SwingUtilities.invokeLater(() -> new RideShareApp(rideShare));
    }

    public RideShareApp(RideShare rideShare) {
        ServerLog log;
        try {
            log = new ServerLog("server.log");
        } catch (IOException e) {
            IO.println("Could not open log: " + e);
            System.exit(1);
            throw new IllegalStateException(e);
        }
        this.rideShare = rideShare;
        connected = new ConnectedDrivers(rideShare);
        window = new MainWindow(rideShare);
        window.onSignUpRider(event -> {
            try {
                this.rideShare.signUpRider(window.getRiderFormName());
                window.showRideShare(this.rideShare);
                window.clearRiderForm();
            } catch (IllegalArgumentException e) {
                window.showError(e.getMessage());
            }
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
        RidesTab rides = window.getRidesTab();
        rides.onRequestRide(event -> {
            try {
                rideShare.request(rides.getRiderId(), rides.getRideType(), rides.getPickup(),
                        rides.getDropoff(), rides.getPartySize());
                window.showRideShare(rideShare);
                rides.clearForm();
                connected.sendStatuses();
            } catch (UserNotFoundException | IllegalArgumentException e) {
                window.showError(e.getMessage());
            }
        });
        RideShareListener listener = () -> SwingUtilities.invokeLater(() -> window.showRideShare(rideShare));
        new Thread(new DriverServer(rideShare, connected, log, listener)).start();
        window.onSave(event -> save());
        window.showRideShare(rideShare);
    }
    private void save() {
        List<String> driverLines = RideShareWriter.driverLines(rideShare.allDrivers());
        List<String> riderLines = RideShareWriter.riderLines(rideShare.allRiders());
        window.setSaveEnabled(false);
        window.showSaveStatus("Saving...");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<Integer> drivers = RideShareWriter.write(pool, Path.of("driver.csv"), driverLines);
        Future<Integer> riders = RideShareWriter.write(pool, Path.of("rider.csv"), riderLines);
        new Thread(() -> waitForSave(pool, drivers, riders)).start();
    }

    private void waitForSave(ExecutorService pool, Future<Integer> drivers, Future<Integer> riders) {
        int driverCount = 0;
        int riderCount = 0;
        String failures = "";
        try {
            try {
                driverCount = drivers.get();
            } catch (ExecutionException e) {
                failures = "driver.csv";
            }
            try {
                riderCount = riders.get();
            } catch (ExecutionException e) {
                if (!failures.isEmpty()) {
                    failures = failures + ", ";
                }
                failures = failures + "rider.csv";
            }
            String message;
            if (failures.isEmpty()) {
                message = "Saved drivers: " + driverCount + ", riders: " + riderCount;
            } else {
                message = "Could not save: " + failures;
            }
            SwingUtilities.invokeLater(() -> window.showSaveStatus(message));
        } catch (InterruptedException e) {
            return;
        } finally {
            pool.close();
            SwingUtilities.invokeLater(() -> window.setSaveEnabled(true));
        }
    }
}
