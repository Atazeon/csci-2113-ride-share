import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class DriverHandler implements Runnable {
    private final Socket socket;
    private final RideShare rideShare;
    private final ConnectedDrivers connected;
    private final ServerLog log;
    private final RideShareListener listener;
    private DriverSession session;

    public DriverHandler(Socket socket, RideShare rideShare, ConnectedDrivers connected,
                         ServerLog log, RideShareListener listener) {
        this.socket = socket;
        this.rideShare = rideShare;
        this.connected = connected;
        this.log = log;
        this.listener = listener;
    }

    @Override
    public void run() {
        String address = socket.getRemoteSocketAddress().toString();
        log.write("Connected: " + address);
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String request;
            while ((request = in.readLine()) != null) {
                log.write(address + ": " + request);
                synchronized (connected) {
                    handle(request, out);
                }
            }
        } catch (IOException e) {
            log.write("Error: " + address + " " + e.getMessage());
        } finally {
            synchronized (connected) {
                if (session != null) {
                    connected.logOut(session);
                    rideShare.setAvailable(session.getDriver(), false);
                    connected.sendStatuses();
                    listener.rideShareChanged();
                }
            }
            log.write("Disconnected: " + address);
        }
    }

    private void handle(String request, PrintWriter out) {
        String[] parts = request.split(",", -1);
        String command = parts[0];
        boolean availability = command.equals("AVAILABLE") || command.equals("UNAVAILABLE");
        boolean login = command.equals("LOGIN") || command.equals("SIGNUP");
        if (session == null && availability) {
            out.println("ERROR,Not logged in");
            return;
        }
        if (session != null && login) {
            out.println("ERROR,Already logged in");
            return;
        }
        int count = command.equals("LOGIN") ? 2 : command.equals("SIGNUP") ? 6 : 1;
        if ((login || availability) && parts.length != count) {
            out.println("ERROR,Bad request: " + request);
            return;
        }
        if (!login && !availability) {
            out.println("ERROR,Unknown request: " + command);
            return;
        }
        if (command.equals("SIGNUP") && !parts[5].equals("true") && !parts[5].equals("false")) {
            out.println("ERROR,Bad request: " + request);
            return;
        }
        try {
            if (command.equals("LOGIN")) {
                int id;
                try {
                    id = Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    out.println("ERROR,Bad request: " + request);
                    return;
                }
                Driver driver = rideShare.findDriver(id);
                DriverSession candidate = new DriverSession(driver, out);
                if (!connected.logIn(candidate)) {
                    out.println("ERROR,Driver " + id + " is already connected");
                    return;
                }
                session = candidate;
            } else if (command.equals("SIGNUP")) {
                int seats;
                try {
                    seats = Integer.parseInt(parts[4]);
                } catch (NumberFormatException e) {
                    out.println("ERROR,Invalid seat count: " + parts[4]);
                    return;
                }
                Driver driver = rideShare.signUpDriver(parts[1], parts[2], parts[3], seats, parts[5].equals("true"));
                session = new DriverSession(driver, out);
                connected.logIn(session);
                listener.rideShareChanged();
            } else {
                rideShare.setAvailable(session.getDriver(), command.equals("AVAILABLE"));
                connected.sendStatuses();
                listener.rideShareChanged();
            }
        } catch (UserNotFoundException | IllegalArgumentException e) {
            out.println("ERROR," + e.getMessage());
        }
    }
}
