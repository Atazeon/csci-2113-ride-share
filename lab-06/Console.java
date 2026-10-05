public class Console {
    private static RideShare rideShare = new RideShare();

    private static int readInt(String prompt) {
        while (true) {
            String input = IO.readln(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                IO.println("Not a number: " + input);
            }
        }
    }

    private static boolean readLuxury() {
        while (true) {
            String input = IO.readln("Luxury (y/n): ");
            if (input.equals("y")) return true;
            if (input.equals("n")) return false;
            IO.println("Please answer y or n");
        }
    }

    private static String readRideType() {
        while (true) {
            String input = IO.readln("Ride type: ");
            if (input.equals("1") || input.equals("2") || input.equals("3")) return input;
            IO.println("Invalid ride type: " + input);
        }
    }

    public static void main(String[] args) {
        while (true) {
            IO.println("---\nMain Menu\n(1) Sign up a driver\n(2) Sign up a rider\n(3) List users\n(4) List vehicles\n(5) Toggle a driver's availability\n(6) List available drivers\n(7) Request a ride\n(8) List rides\n(9) List ride waitlist\n(10) Complete a ride\n(q) Quit");
            String input = IO.readln("Your choice: ");
            if (input.equals("1")) {
                String name = IO.readln("Name: ");
                int zone = readInt("Zone: ");
                String plate = IO.readln("Plate: ");
                int seats = readInt("Seats: ");
                boolean luxury = readLuxury();
                int previousBookings = rideShare.allRides().size();
                try {
                    rideShare.signUpDriver(name, zone, plate, seats, luxury);
                } catch (IllegalArgumentException e) {
                    IO.println(e.getMessage());
                    continue;
                }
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
                int id = readInt("Driver id: ");
                try {
                    Driver driver = rideShare.findDriver(id);
                    boolean becomingAvailable = !driver.isAvailable();
                    Ride booked = rideShare.toggleAvailability(driver);
                    IO.println(driver.getName() + " is now "
                            + (becomingAvailable ? "AVAILABLE" : "UNAVAILABLE"));
                    if (booked != null) {
                        IO.println("Booked " + booked);
                    }
                } catch (UserNotFoundException e) {
                    IO.println(e.getMessage());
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
                int id = readInt("Rider id: ");
                Rider rider;
                try {
                    rider = rideShare.findRider(id);
                } catch (UserNotFoundException e) {
                    IO.println(e.getMessage());
                    continue;
                }
                IO.println("(1) Standard\n(2) XL\n(3) Luxury");
                String type = readRideType();
                int pickup = readInt("Pickup zone: ");
                int dropoff = readInt("Dropoff zone: ");
                int partySize = readInt("Party size: ");
                Ride ride;
                try {
                    if (type.equals("1")) {
                        ride = new StandardRide(rider, pickup, dropoff, partySize);
                    } else if (type.equals("2")) {
                        ride = new XLRide(rider, pickup, dropoff, partySize);
                    } else {
                        ride = new LuxuryRide(rider, pickup, dropoff, partySize);
                    }
                } catch (IllegalArgumentException e) {
                    IO.println(e.getMessage());
                    continue;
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
            } else if (input.equals("10")) {
                MyArrayList<Ride> rides = rideShare.allRides();
                boolean inProgress = false;
                for (int i = 0; i < rides.size(); i++) {
                    if (!rides.get(i).isCompleted()) {
                        IO.println(rides.get(i));
                        inProgress = true;
                    }
                }
                if (!inProgress) {
                    IO.println("No rides in progress");
                    continue;
                }
                int id = readInt("Ride id: ");
                try {
                    Ride completed = rideShare.completeRide(id);
                    Driver driver = completed.getDriver();
                    IO.println("Completed Ride #" + completed.getId() + ": " + driver.getName()
                            + " is now AVAILABLE in zone " + driver.getZone());
                    Ride booked = rideShare.serveWaitlist(driver);
                    if (booked != null) {
                        IO.println("Booked " + booked);
                    }
                } catch (RideNotInProgressException e) {
                    IO.println(e.getMessage());
                }
            } else if (input.equals("q")) {
                IO.println("Goodbye!");
                break;
            } else {
                IO.println("Invalid choice: " + input);
            }
        }
    }
}
