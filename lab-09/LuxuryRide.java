public class LuxuryRide extends Ride {
    public LuxuryRide(Rider rider, String pickupZone, String dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver) && driver.getVehicle().isLuxury();
    }

    @Override
    public double fare(int miles) {
        return Math.max(15.00, 2 * (2.50 + 1.25 * miles));
    }

    @Override
    protected String typeName() { return "Luxury"; }

    @Override
    public String toString() {
        return super.toString();
    }
}
