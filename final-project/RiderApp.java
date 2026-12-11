import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

//connects the riders windows to the server
public class RiderApp {
    //refers to the object that manages communication witht the server
    private final ClientConnection connection;
    //refers to the riders login window and sign up dialog
    private final LoginWindow login;
    //refers to the riders main window
    private final RiderWindow window;
    //temporarily holds the parts of each status line until the full status arrives
    private final List<String[]> statusLines = new ArrayList<>();
    //tracks whether the app is currently collecting a status message
    private boolean receivingStatus;
    //keeps track of if the app has been closed
    private boolean closed;

    //connects to the server and creates the rider app on the EDT
    public static void main(String[] args) {
        ClientConnection connection;
        try {
            connection = new ClientConnection("localhost", 5051);
        } catch (IOException e) {
            System.out.println("Could not connect: " + e.getMessage());
            return;
        }
        SwingUtilities.invokeLater(() -> new RiderApp(connection));
    }

    //constructor sets the connection, creates the windows, and starts a background thread to listen for server messages
    public RiderApp(ClientConnection connection) {
        this.connection = connection;
        window = new RiderWindow(message -> connection.send(message), () -> close());
        login = new LoginWindow(false, message -> connection.send(message), () -> close());
        new Thread(() -> connection.listen(message ->
                SwingUtilities.invokeLater(() -> receive(message)))).start();
    }

    //handles server messages and updates the windows on the EDT
    private void receive(String message) {
        if (closed) return;
        if (message.startsWith("WELCOME,")) {
            String[] parts = message.split(",", 3);
            login.dispose();
            window.welcome(parts[1], parts[2]);
        } else if (message.startsWith("ZONES,")) {
            window.showZones(message.split(",", -1));
        } else if (message.startsWith("ERROR,")) {
            login.showError(message.substring(6));
            window.showError(message.substring(6));
        } else if (message.equals("STATUS")) {
            receivingStatus = true;
            statusLines.clear();
        } else if (message.equals("END") && receivingStatus) {
            receivingStatus = false;
            window.showStatus(statusLines);
        } else if (message.equals("Disconnected.")) {
            receivingStatus = false;
            login.disconnected();
            window.disconnected();
        } else if (receivingStatus) {
            statusLines.add(message.split(",", -1));
        }
    }

    //marks the app as closed, closes the windows, and closes the server connection on a background thread
    private void close() {
        closed = true;
        login.dispose();
        window.dispose();
        new Thread(() -> {
            try {
                connection.close();
            } catch (IOException e) {
                System.out.println("Could not close connection: " + e.getMessage());
            }
        }).start();
    }
}
