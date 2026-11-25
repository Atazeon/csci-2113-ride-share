import java.io.IOException;
import java.lang.IO;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DriverServer implements Runnable {
    private final RideShare rideShare;
    private final ConnectedDrivers connected;
    private final ServerLog log;
    private final RideShareListener listener;

    public DriverServer(RideShare rideShare, ConnectedDrivers connected, ServerLog log, RideShareListener listener) {
        this.rideShare = rideShare;
        this.connected = connected;
        this.log = log;
        this.listener = listener;
    }

    @Override
    public void run() {
        try (ServerSocket server = new ServerSocket(5050);
             ExecutorService pool = Executors.newFixedThreadPool(10)) {
            while (true) {
                Socket socket = server.accept();
                pool.execute(new DriverHandler(socket, rideShare, connected, log, listener));
            }
        } catch (IOException e) {
            IO.println("Server stopped: " + e.getMessage());
        }
    }
}
