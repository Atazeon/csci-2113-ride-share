public class Vehicle {
    private String plate;
    private int seats;
    boolean luxury;
    public Vehicle(String plate, int seats, boolean luxury){
        if (seats < 1) {
            throw new IllegalArgumentException("Invalid seat count: " + seats);
        }
        this.plate = plate;
        this.seats = seats;
        this.luxury = luxury;
    }
    public Vehicle(String plate, int seats) {
        this(plate, seats, false);
    }

    public Vehicle(String plate) {
        this(plate, 4, false);
    }

    public String getPlate() {
        return this.plate;
    }
    public boolean isLuxury() {
        return this.luxury;
    }
    public int getSeats() {
        return this.seats;
    }

    public String toString() {
        return String.format("%s (%d seater%s)", this.plate, this.seats,
                             this.luxury ? ", luxury" : "");
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Vehicle)) {
            return false;
        }
        Vehicle vehicle = (Vehicle) other;
        return this.plate == null ? vehicle.getPlate() == null : this.plate.equals(vehicle.getPlate());
    }

    @Override
    public int hashCode() {
        return this.plate == null ? 0 : this.plate.hashCode();
    }
}
