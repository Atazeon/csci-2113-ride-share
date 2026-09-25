public class Console {
    private static RideShare rideShare = new RideShare();

    public static void main(String[] args) {
        while (true) {
            IO.println("---\nMain Menu\n(1) Sign up a driver\n(2) Sign up a rider\n(3) List users\n(4) List vehicles\n(5) Toggle a driver's availability\n(6) List available drivers\n(7) Request a ride\n(8) List rides\n(q) Quit");
            String input = IO.readln("Your choice: ");
            if (input.equals("1")) {
                String name = IO.readln("Name: ");
                int zone = Integer.parseInt(IO.readln("Zone: "));
                String plate = IO.readln("Plate: ");
                int seats = Integer.parseInt(IO.readln("Seats: "));
                boolean luxury = IO.readln("Luxury (y/n): ").equals("y");
                rideShare.signUpDriver(name, zone, plate, seats, luxury);
                IO.println("Driver added");
            } else if (input.equals("2")) {
                String name = IO.readln("Name: ");
                rideShare.signUpRider(name);
                IO.println("Rider added");
            } else if (input.equals("3")) {
                User[] users = rideShare.allUsers();
                if(users.length == 0) {
                    IO.println("No users");
                    continue;
                }
                for (int i = 0; i < users.length; i++) {
                    IO.println(users[i]);
                }
            } else if (input.equals("4")) {
                Vehicle[] vehicles = rideShare.allVehicles();
                if (vehicles.length == 0) {
                    IO.println("No vehicles");
                }
                for (Vehicle vehicle : vehicles) {
                    IO.println(vehicle);
                }
            } else if (input.equals("5")) {
                int id = Integer.parseInt(IO.readln("Driver id: "));
                Driver driver = rideShare.findDriver(id);
                if (driver == null) {
                    IO.println("No driver with id " + id);
                } else {
                    driver.setAvailable(!driver.isAvailable());
                    IO.println(driver.getName() + " is now "
                            + (driver.isAvailable() ? "AVAILABLE" : "UNAVAILABLE"));
                }
            } else if (input.equals("6")) {
                Driver[] drivers = rideShare.availableDrivers();
                if (drivers.length == 0) {
                    IO.println("No available drivers");
                }
                for (Driver driver : drivers) {
                    IO.println(driver);
                }
            } else if (input.equals("7")) {
                int id = Integer.parseInt(IO.readln("Rider id: "));
                Rider rider = rideShare.findRider(id);
                if (rider == null) {
                    IO.println("No rider with id " + id);
                    continue;
                }
                IO.println("(1) Standard\n(2) XL\n(3) Luxury");
                String type = IO.readln("Ride type: ");
                int pickup = Integer.parseInt(IO.readln("Pickup zone: "));
                int dropoff = Integer.parseInt(IO.readln("Dropoff zone: "));
                int partySize = Integer.parseInt(IO.readln("Party size: "));
                Ride ride;
                if (type.equals("1")) {
                    ride = new StandardRide(rider, pickup, dropoff, partySize);
                } else if (type.equals("2")) {
                    ride = new XLRide(rider, pickup, dropoff, partySize);
                } else {
                    ride = new LuxuryRide(rider, pickup, dropoff, partySize);
                }
                Ride booked = rideShare.bookRide(ride);
                IO.println(booked == null ? "No driver available" : "Booked " + booked);
            } else if (input.equals("8")) {
                Ride[] rides = rideShare.allRides();
                if (rides.length == 0) {
                    IO.println("No rides");
                }
                for (Ride ride : rides) {
                    IO.println(ride);
                }
            } else if (input.equals("q")) {
                IO.println("Goodbye!");
                break;
            }
        }
    }
}
