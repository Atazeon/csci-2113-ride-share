//stores the id, name, and ratings shared by drivers and riders
public abstract class User {
    //stores the next unused id for a new driver or rider
    private static int nextId = 1;
    //stores the users id
    private final int id;
    //stores the users name
    private final String name;
    //stores the sum of all stars the user has received
    private int ratingSum;
    //stores the number of ratings the user has received
    private int ratingCount;

    //constructor stores the name and id and advances the shared id counter if needed
    public User(String name) {
        this(nextId, name);
    }

    //constructor stores the name and id and advances the shared id counter if needed
    public User(int id, String name) {
        this.id = id;
        this.name = name;
        if (id >= nextId) nextId = id + 1;
    }

    //returns the users id
    public int getId() { return id; }
    //returns the users name
    public String getName() { return name; }
    //returns the average of all received ratings or zero if there are no ratings
    public double getRating() {
        if (ratingCount == 0) return 0.0;
        return (double) ratingSum / ratingCount;
    }

    //checks that the stars are from one to five and adds them to the rating sum and count
    public void addRating(int stars) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Invalid rating: " + stars);
        }
        ratingSum += stars;
        ratingCount++;
    }
}
