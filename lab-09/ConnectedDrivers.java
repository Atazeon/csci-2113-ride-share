import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Set;

public class ConnectedDrivers {
    private final RideShare rideShare;
    private final Set<DriverSession> loggedIn = new HashSet<>();

    public ConnectedDrivers(RideShare rideShare) { this.rideShare = rideShare; }

    public synchronized boolean logIn(DriverSession session) {
        if (!loggedIn.add(session)) return false;
        Driver driver = session.getDriver();
        session.getOut().println("WELCOME," + driver.getId() + "," + driver.getName());
        sendStatus(session);
        return true;
    }

    public synchronized void logOut(DriverSession session) { loggedIn.remove(session); }

    public synchronized void sendStatuses() {
        for (DriverSession session : loggedIn) sendStatus(session);
    }

    private void sendStatus(DriverSession session) {
        synchronized (rideShare) {
            Driver driver = session.getDriver();
            PrintWriter out = session.getOut();
            out.println("STATUS");
            out.println(driver.isAvailable() ? "AVAILABLE" : "UNAVAILABLE");
            for (Ride ride : rideShare.openRidesFor(driver)) {
                int miles = rideShare.getGraph().shortestDistance(driver.getZone(), ride.getPickupZone());
                out.println("RIDE," + ride.getId() + "," + ride.typeName() + "," + ride.getRider().getName()
                        + "," + ride.getPickupZone() + "," + ride.getDropoffZone()
                        + "," + ride.getPartySize() + "," + miles);
            }
            out.println("END");
        }
    }
}
