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

//starts the server application and connects its window to the server model
public class RideShareApp {
    //refers to the shared server model containing drivers, riders, and rides
    private final RideShare rideShare;
    //refers to the servers main window
    private final MainWindow window;
    //shared object that manages logged in clients and processes their requests
    private final ConnectedClients connected;

    //loads the zone file and optional user files, opens the log, and creates the server window on the EDT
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
        ServerLog log;
        try {
            log = new ServerLog("server.log");
        } catch (IOException e) {
            IO.println("Could not open log: " + e);
            System.exit(1);
            return;
        }
        SwingUtilities.invokeLater(() -> new RideShareApp(rideShare, log));
    }

    //constructor creates the server window, connects its listeners, and starts the driver and rider servers
    public RideShareApp(RideShare rideShare, ServerLog log) {
        this.rideShare = rideShare;
        window = new MainWindow(rideShare);
        RideShareListener listener = () -> SwingUtilities.invokeLater(() -> window.showRideShare(rideShare));
        connected = new ConnectedClients(rideShare, listener);
        window.onSignUpRider(event -> {
            try {
                this.rideShare.signUpRider(window.getRiderFormName());
                window.showRideShare(this.rideShare);
                window.clearRiderForm();
                new Thread(() -> log.write("Operator signed up rider")).start();
                connected.sendStatuses();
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
                new Thread(() -> log.write("Operator signed up driver")).start();
                connected.sendStatuses();
            } catch (NumberFormatException e) {
                window.showError("Seats must be a whole number.");
            } catch (IllegalArgumentException e) {
                window.showError(e.getMessage());
            }
        });
        new Thread(new RideShareServer(5050, true, connected, log)).start();
        new Thread(new RideShareServer(5051, false, connected, log)).start();
        window.onSave(event -> save());
        window.showRideShare(rideShare);
    }
    //copies the user data into text and starts writing both files on background threads
    private void save() {
        List<String> driverLines;
        List<String> riderLines;
        synchronized (rideShare) {
            driverLines = RideShareWriter.driverLines(rideShare.allDrivers());
            riderLines = RideShareWriter.riderLines(rideShare.allRiders());
        }
        window.setSaveEnabled(false);
        window.showSaveStatus("Saving...");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<Integer> drivers = RideShareWriter.write(pool, Path.of("driver.csv"), driverLines);
        Future<Integer> riders = RideShareWriter.write(pool, Path.of("rider.csv"), riderLines);
        new Thread(() -> waitForSave(pool, drivers, riders)).start();
    }

    //waits for both file writes off the EDT, handles failures, and updates the save controls on the EDT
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
