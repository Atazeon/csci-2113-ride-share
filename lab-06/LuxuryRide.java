public class LuxuryRide extends Ride {
    public LuxuryRide(Rider rider, int pickupZone, int dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver) && driver.getVehicle().isLuxury();
    }

    @Override
    public double fare() {
        return Math.max(15.00, 2 * (2.50 + 1.25 * getMiles()));
    }

    @Override
    protected String typeName() { return "Luxury"; }

    @Override
    public String toString() {
        return super.toString();
    }
}
