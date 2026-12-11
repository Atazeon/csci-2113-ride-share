//stores a vehicles plate, seat count, and luxury status
public class Vehicle {
    //stores the vehicles plate
    private String plate;
    //stores the vehicles seat count
    private int seats;
    //keeps track of if the vehicle is a luxury vehicle
    boolean luxury;
    //constructor checks and stores the vehicle information using default values when they are omitted
    public Vehicle(String plate, int seats, boolean luxury){
        if (seats < 1) {
            throw new IllegalArgumentException("Invalid seat count: " + seats);
        }
        this.plate = plate;
        this.seats = seats;
        this.luxury = luxury;
    }
    //constructor checks and stores the vehicle information using default values when they are omitted
    public Vehicle(String plate, int seats) {
        this(plate, seats, false);
    }

    //constructor checks and stores the vehicle information using default values when they are omitted
    public Vehicle(String plate) {
        this(plate, 4, false);
    }

    //returns the vehicles plate
    public String getPlate() {
        return this.plate;
    }
    //returns whether the vehicle is a luxury vehicle
    public boolean isLuxury() {
        return this.luxury;
    }
    //returns the vehicles seat count
    public int getSeats() {
        return this.seats;
    }

    //returns a text description of the vehicles plate, seats, and luxury status
    public String toString() {
        return String.format("%s (%d seater%s)", this.plate, this.seats,
                             this.luxury ? ", luxury" : "");
    }

    //checks whether another object is a vehicle with the same plate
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

    //returns a hash code based on the vehicles plate
    @Override
    public int hashCode() {
        return this.plate == null ? 0 : this.plate.hashCode();
    }
}
