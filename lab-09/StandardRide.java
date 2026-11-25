public class StandardRide extends Ride {
    public StandardRide(Rider rider, String pickupZone, String dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver);
    }

    @Override
    public double fare(int miles) {
        return 2.50 + 1.25 * miles;
    }

    @Override
    protected String typeName() { return "Standard"; }

    @Override
    public String toString() {
        return super.toString();
    }
}
