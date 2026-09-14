public class RideLog {
    private Ride[] rides = new Ride[100];
    private int count = 0;

    void addRideRecord(Ride ride) {
        this.rides[this.count] = ride;
        this.count += 1;
    }
    int count(){return this.count;}
    Ride findMostExpensiveRide() {
        Ride mostExpensive = null;
        for (int i = 0; i < this.count; i++) {
            if (mostExpensive == null || this.rides[i].getFare() > mostExpensive.getFare()) {
                mostExpensive = this.rides[i];
            }
        }
        return mostExpensive;
    }
    Ride findRide(Driver driver) {
        for (int i = 0; i < this.count; i++) {
            if (this.rides[i].getDriver().equals(driver)) {
                return this.rides[i];
            }
        }
        return null;
    }
}
