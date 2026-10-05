public class XLRide extends Ride {
    public XLRide(Rider rider, int pickupZone, int dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver) && driver.getVehicle().getSeats() >= 6;
    }

    @Override
    public double fare() {
        return 3.50 + 1.75 * getMiles();
    }

    @Override
    protected String typeName() { return "XL"; }

    @Override
    public String toString() {
        return super.toString();
    }
}
