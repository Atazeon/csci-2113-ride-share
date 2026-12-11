import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//accepts driver or rider connections and runs their handlers on a thread pool
public class RideShareServer implements Runnable {
    //stores the port this server listens on
    private final int port;
    //identifies the type of client connected (true if driver)
    private final boolean driverClients;
    //shared object that manages logged in clients and processes their requests
    private final ConnectedClients connected;
    //shared object that writes server events to the log file
    private final ServerLog log;

    //constructor sets the port, client type, shared client manager, and log
    public RideShareServer(int port, boolean driverClients, ConnectedClients connected, ServerLog log) {
        this.port = port;
        this.driverClients = driverClients;
        this.connected = connected;
        this.log = log;
    }

    //accepts client connections and runs their handlers on a pool of five threads
    @Override
    public void run() {
        try (ServerSocket server = new ServerSocket(port);
             ExecutorService pool = Executors.newFixedThreadPool(5)) {
            while (true) {
                Socket socket = server.accept();
                pool.execute(new ClientHandler(socket, driverClients, connected, log));
            }
        } catch (IOException e) {
            System.out.println("Server stopped: " + e.getMessage());
            log.write("Server stopped on port " + port + ": " + e.getMessage());
        }
    }
}
