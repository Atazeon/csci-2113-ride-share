public class Rider extends User {
    public Rider(String name, double rating) {
        super(name, rating);
    }

    public String toString() {
        return "Rider #" + getId() + " " + getName();
    }
}
