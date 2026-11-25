public class XLRide extends Ride {
    public XLRide(Rider rider, String pickupZone, String dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver) && driver.getVehicle().getSeats() >= 6;
    }

    @Override
    public double fare(int miles) {
        return 3.50 + 1.75 * miles;
    }

    @Override
    protected String typeName() { return "XL"; }

    @Override
    public String toString() {
        return super.toString();
    }
}
