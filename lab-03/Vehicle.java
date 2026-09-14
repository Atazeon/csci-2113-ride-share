public class Vehicle {
    private String plate;
    private int seats;

    public Vehicle(String plate, int seats) {
        this.plate = plate;
        this.seats = (seats < 1) ? 1 : seats;
    }

    public Vehicle(String plate) {
        this(plate, 4);
    }

    public String getPlate() {
        return this.plate;
    }

    public int getSeats() {
        return this.seats;
    }

    public String toString() {
        return String.format("%s (%d seater)", this.plate, this.seats);
    }

    public boolean equals(Vehicle other) {
        return this.plate.equals(other.getPlate());
    }
}
