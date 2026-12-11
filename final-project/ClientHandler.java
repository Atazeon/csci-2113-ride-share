import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

//reads and processes requests from one driver or rider connection
public class ClientHandler implements Runnable {
    //servers network connection to client to send and receive data
    private final Socket socket;
    //identifies the type of client connected (true if driver)
    private final boolean driverClient;
    //shared object that manages logged in clients and processes their requests
    private final ConnectedClients connected;
    //shared object that writes server events to the log file
    private final ServerLog log;

    //Constructor sets socket, driverClient, connected, and log
    public ClientHandler(Socket socket, boolean driverClient, ConnectedClients connected, ServerLog log) {
        this.socket = socket;
        this.driverClient = driverClient;
        this.connected = connected;
        this.log = log;
    }
    //reads and logs client requests, passes them to connected to be handled, and cleans up when the client disconnects
    @Override
    public void run() {
        String address = socket.getRemoteSocketAddress().toString();
        String role = driverClient ? "Driver" : "Rider";
        ClientSession session = new ClientSession(socket, driverClient, log);
        log.write("Connected: " + role + " " + address);
        new Thread(() -> session.writeMessages()).start();
        try (socket; BufferedReader in = new BufferedReader(new InputStreamReader(
                socket.getInputStream(), StandardCharsets.UTF_8))) {
            String request;
            while ((request = in.readLine()) != null) {
                log.write(role + " " + address + ": " + request);
                connected.handle(session, request);
            }
        } catch (IOException e) {
            log.write("Connection error: " + address + " " + e.getMessage());
        } finally {
            session.close();
            connected.disconnect(session);
            log.write("Disconnected: " + role + " " + address);
        }
    }
}
