import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

//manages logged in clients and processes their requests using the shared server model
public class ConnectedClients {
    //refers to the shared server model containing drivers, riders, and rides
    private final RideShare rideShare;
    //holds the sessions of clients that have successfully logged in
    private final List<ClientSession> sessions = new ArrayList<>();
    //notifies the server window when the server data changes
    private final RideShareListener listener;

    //constructor sets rideShare and listener
    public ConnectedClients(RideShare rideShare, RideShareListener listener) {
        this.rideShare = rideShare;
        this.listener = listener;
    }

    //checks and processes a client request, sends an error if rejected, and sends status updates and notifies the server window when data changes
    public synchronized void handle(ClientSession session, String request) {
        String[] parts = request.split(",", -1);
        String verb = parts[0];
        boolean driver = session.isDriverClient();
        boolean login = verb.equals("LOGIN") || verb.equals("SIGNUP");
        boolean known = login || verb.equals("RATE") || (driver
                ? verb.equals("AVAILABLE") || verb.equals("UNAVAILABLE") || verb.equals("CLAIM")
                    || verb.equals("START") || verb.equals("COMPLETE")
                : verb.equals("REQUEST"));
        if (!known) {
            session.send("ERROR,Unknown request: " + verb);
            return;
        }
        if (login && session.getUser() != null) {
            session.send("ERROR,Already logged in");
            return;
        }
        if (!login && session.getUser() == null) {
            session.send("ERROR,Not logged in");
            return;
        }
        int count = 1;
        if (verb.equals("LOGIN") || verb.equals("CLAIM")) count = 2;
        if (verb.equals("SIGNUP")) count = driver ? 6 : 2;
        if (verb.equals("RATE")) count = 3;
        if (verb.equals("REQUEST")) count = 5;
        if (parts.length != count || (driver && verb.equals("SIGNUP")
                && !parts[5].equals("true") && !parts[5].equals("false"))) {
            session.send("ERROR,Bad request: " + request);
            return;
        }
        try {
            synchronized (rideShare) {
                if (verb.equals("LOGIN")) {
                    int id = number(parts[1], request);
                    User user = driver ? rideShare.findDriver(id) : rideShare.findRider(id);
                    for (ClientSession other : sessions) {
                        if (other.isDriverClient() == driver && other.getUser() == user) {
                            throw new IllegalArgumentException((driver ? "Driver " : "Rider ")
                                    + id + " is already connected");
                        }
                    }
                    logIn(session, user);
                } else if (verb.equals("SIGNUP")) {
                    User user;
                    if (driver) {
                        int seats;
                        try {
                            seats = Integer.parseInt(parts[4]);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Invalid seat count: " + parts[4]);
                        }
                        user = rideShare.signUpDriver(parts[1], parts[2], parts[3], seats, parts[5].equals("true"));
                    } else {
                        user = rideShare.signUpRider(parts[1]);
                    }
                    logIn(session, user);
                    sendStatusesExcept(session);
                    listener.rideShareChanged();
                } else {
                    User user = session.getUser();
                    if (verb.equals("RATE")) {
                        int rideId = number(parts[1], request);
                        int stars = number(parts[2], request);
                        rideShare.rate(user, rideId, stars);
                    } else if (verb.equals("REQUEST")) {
                        int party = number(parts[4], request);
                        rideShare.request(user.getId(), parts[1], parts[2], parts[3], party);
                    } else {
                        Driver current = (Driver) user;
                        if (verb.equals("CLAIM")) rideShare.claim(current, number(parts[1], request));
                        else if (verb.equals("START")) rideShare.start(current);
                        else if (verb.equals("COMPLETE")) rideShare.complete(current);
                        else rideShare.setAvailable(current, verb.equals("AVAILABLE"));
                    }
                    sendStatuses();
                    listener.rideShareChanged();
                }
            }
        } catch (UserNotFoundException | IllegalArgumentException e) {
            session.send("ERROR," + e.getMessage());
        }
    }

    //converts text to an integer or throws a bad request error if it is not a whole number
    private int number(String value, String request) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad request: " + request);
        }
    }

    //sets the sessions user, adds the session to the logged in list, and queues the welcome message, zones for riders, and the users status
    private void logIn(ClientSession session, User user) {
        session.setUser(user);
        sessions.add(session);
        List<String> lines = new ArrayList<>();
        lines.add("WELCOME," + user.getId() + "," + user.getName());
        if (!session.isDriverClient()) {
            List<String> zones = new ArrayList<>(rideShare.getGraph().getZones());
            Collections.sort(zones);
            lines.add("ZONES," + String.join(",", zones));
        }
        lines.addAll(status(session));
        session.sendLines(lines);
    }

    //removes the session, handles any driver disconnect changes, then sends updated statuses and notifies the server window
    public synchronized void disconnect(ClientSession session) {
        if (sessions.remove(session) && session.isDriverClient()) {
            rideShare.disconnect((Driver) session.getUser());
        }
        sendStatuses();
        listener.rideShareChanged();
    }

    //queues an updated status for every logged in client
    public synchronized void sendStatuses() { sendStatusesExcept(null); }

    //queues an updated status for every logged in client except the given session
    private void sendStatusesExcept(ClientSession except) {
        synchronized (rideShare) {
            for (ClientSession session : sessions) {
                if (session != except) session.sendLines(status(session));
            }
        }
    }

    //formats a number as text with two decimal places and a decimal point
    private String decimal(double value) { return String.format(Locale.US, "%.2f", value); }

    //builds and returns the status lines for this sessions driver or rider
    private List<String> status(ClientSession session) {
        List<String> lines = new ArrayList<>();
        lines.add("STATUS");
        if (session.isDriverClient()) {
            Driver driver = (Driver) session.getUser();
            lines.add(driver.isAvailable() ? "AVAILABLE" : "UNAVAILABLE");
            Ride current = rideShare.currentRide(driver);
            if (current != null) {
                lines.add("CURRENT," + current.getId() + "," + current.getState() + ","
                        + current.getRider().getName() + "," + decimal(current.getRider().getRating())
                        + "," + current.getPickupZone() + "," + current.getDropoffZone() + "," + current.getPartySize());
            }
            for (Ride ride : rideShare.openRidesFor(driver)) {
                int miles = rideShare.getGraph().shortestDistance(driver.getZone(), ride.getPickupZone())
                        + rideShare.getGraph().shortestDistance(ride.getPickupZone(), ride.getDropoffZone());
                lines.add("RIDE," + ride.getId() + "," + ride.getRider().getName() + ","
                        + decimal(ride.getRider().getRating()) + "," + ride.getPickupZone() + ","
                        + ride.getDropoffZone() + "," + miles + "," + decimal(rideShare.fare(ride)));
            }
            for (Ride ride : rideShare.completedRidesFor(driver)) {
                lines.add("DONE," + ride.getId() + "," + ride.getRider().getName() + ","
                        + ride.getPickupZone() + "," + ride.getDropoffZone());
            }
        } else {
            for (Ride ride : rideShare.ridesFor((Rider) session.getUser())) {
                int miles = rideShare.getGraph().shortestDistance(ride.getPickupZone(), ride.getDropoffZone());
                Driver driver = ride.getDriver();
                String details = driver == null ? "-,-,-" : driver.getName() + ","
                        + decimal(driver.getRating()) + "," + driver.getVehicle().getPlate();
                lines.add("RIDE," + ride.getId() + "," + ride.getState() + "," + ride.typeName()
                        + "," + ride.getPickupZone() + "," + ride.getDropoffZone() + "," + ride.getPartySize()
                        + "," + miles + "," + decimal(rideShare.fare(ride)) + "," + details);
            }
        }
        lines.add("END");
        return lines;
    }
}
