public class StandardRide extends Ride {
    public StandardRide(Rider rider, int pickupZone, int dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver);
    }

    @Override
    public double fare() {
        return 2.50 + 1.25 * getMiles();
    }

    @Override
    protected String typeName() { return "Standard"; }

    @Override
    public String toString() {
        return super.toString();
    }
}
