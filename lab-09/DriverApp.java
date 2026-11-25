import java.io.IOException;
import java.lang.IO;
import javax.swing.SwingUtilities;

public class DriverApp {
    private final DriverConnection connection;
    private final DriverWindow window;
    private boolean available;
    private boolean status;

    public static void main(String[] args) {
        DriverConnection connection;
        try {
            connection = new DriverConnection("localhost", 5050);
        } catch (IOException e) {
            IO.println("Could not connect: " + e.getMessage());
            return;
        }
        SwingUtilities.invokeLater(() -> new DriverApp(connection));
    }

    public DriverApp(DriverConnection connection) {
        this.connection = connection;
        window = new DriverWindow(() -> close());
        window.onLogin(event -> connection.send("LOGIN," + window.getLoginId()));
        window.onSignUp(event -> connection.send(window.getSignupRequest()));
        window.onAvailability(event -> connection.send(available ? "UNAVAILABLE" : "AVAILABLE"));
        new Thread(() -> connection.listen(message ->
                SwingUtilities.invokeLater(() -> receive(message)))).start();
    }

    private void receive(String message) {
        if (message.startsWith("WELCOME,")) {
            String[] parts = message.split(",", 3);
            window.welcome(parts[1], parts[2]);
        } else if (message.startsWith("ERROR,")) {
            window.showError(message.substring(6));
        } else if (message.equals("STATUS")) {
            status = true;
            window.clearRides();
        } else if (message.equals("END")) {
            status = false;
        } else if (status && (message.equals("AVAILABLE") || message.equals("UNAVAILABLE"))) {
            available = message.equals("AVAILABLE");
            window.showAvailability(available);
        } else if (status && message.startsWith("RIDE,")) {
            window.showRide(message.split(",", -1));
        } else if (message.equals("Disconnected.")) {
            window.disconnected();
            close();
        }
    }

    private void close() {
        try {
            connection.close();
        } catch (IOException e) {
            window.showError("Could not close connection: " + e.getMessage());
        }
    }
}
