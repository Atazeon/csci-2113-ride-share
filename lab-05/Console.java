public class Console {
    private static RideShare rideShare = new RideShare();

    public static void main(String[] args) {
        while (true) {
            IO.println("---\nMain Menu\n(1) Sign up a driver\n(2) Sign up a rider\n(3) List users\n(4) List vehicles\n(5) Toggle a driver's availability\n(6) List available drivers\n(7) Request a ride\n(8) List rides\n(9) List ride waitlist\n(q) Quit");
            String input = IO.readln("Your choice: ");
            if (input.equals("1")) {
                String name = IO.readln("Name: ");
                int zone = Integer.parseInt(IO.readln("Zone: "));
                String plate = IO.readln("Plate: ");
                int seats = Integer.parseInt(IO.readln("Seats: "));
                boolean luxury = IO.readln("Luxury (y/n): ").equals("y");
                int previousBookings = rideShare.allRides().size();
                rideShare.signUpDriver(name, zone, plate, seats, luxury);
                IO.println("Driver added");
                MyArrayList<Ride> bookings = rideShare.allRides();
                if (bookings.size() > previousBookings) {
                    IO.println("Booked " + bookings.get(previousBookings));
                }
            } else if (input.equals("2")) {
                String name = IO.readln("Name: ");
                rideShare.signUpRider(name);
                IO.println("Rider added");
            } else if (input.equals("3")) {
                MyArrayList<User> users = rideShare.allUsers();
                if(users.isEmpty()) {
                    IO.println("No users");
                    continue;
                }
                for (int i = 0; i < users.size(); i++) {
                    IO.println(users.get(i));
                }
            } else if (input.equals("4")) {
                MyArrayList<Vehicle> vehicles = rideShare.allVehicles();
                if (vehicles.isEmpty()) {
                    IO.println("No vehicles");
                }
                for (int i = 0; i < vehicles.size(); i++) {
                    IO.println(vehicles.get(i));
                }
            } else if (input.equals("5")) {
                int id = Integer.parseInt(IO.readln("Driver id: "));
                Driver driver = rideShare.findDriver(id);
                if (driver == null) {
                    IO.println("No driver with id " + id);
                } else {
                    boolean becomingAvailable = !driver.isAvailable();
                    Ride booked = rideShare.toggleAvailability(driver);
                    IO.println(driver.getName() + " is now "
                            + (becomingAvailable ? "AVAILABLE" : "UNAVAILABLE"));
                    if (booked != null) {
                        IO.println("Booked " + booked);
                    }
                }
            } else if (input.equals("6")) {
                MyArrayList<Driver> drivers = rideShare.availableDrivers();
                if (drivers.isEmpty()) {
                    IO.println("No available drivers");
                }
                for (int i = 0; i < drivers.size(); i++) {
                    IO.println(drivers.get(i));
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
                IO.println(booked == null ? "No driver available, added to the waitlist" : "Booked " + booked);
            } else if (input.equals("8")) {
                MyArrayList<Ride> rides = rideShare.allRides();
                if (rides.isEmpty()) {
                    IO.println("No rides");
                }
                for (int i = 0; i < rides.size(); i++) {
                    IO.println(rides.get(i));
                }
            } else if (input.equals("9")) {
                MyArrayList<Ride> waiting = rideShare.allWaitingRides();
                if (waiting.isEmpty()) {
                    IO.println("No rides in the waitlist");
                }
                for (int i = 0; i < waiting.size(); i++) {
                    IO.println(waiting.get(i));
                }
            } else if (input.equals("q")) {
                IO.println("Goodbye!");
                break;
            }
        }
    }
}
