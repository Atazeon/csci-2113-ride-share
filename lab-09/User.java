public abstract class User {
    private static int nextId = 1;
    private int id;
    private String name;
    private double rating;

    public User(String name, double rating) {
        this.name = name;
        this.setRating(rating);
        this.id = nextId;
        nextId++;
    }

    public User(int id, String name, double rating) {
        this.id = id;
        this.name = name;
        setRating(rating);
        if (id >= nextId) {
            nextId = id + 1;
        }
    }

    public int getId() { return this.id; }
    public String getName() { return this.name; }
    public double getRating() { return this.rating; }

    public void setRating(double rating) {
        if (rating < 0.0) {
            this.rating = 0.0;
        } else if (rating > 5.0) {
            this.rating = 5.0;
        } else {
            this.rating = rating;
        }
    }
}

