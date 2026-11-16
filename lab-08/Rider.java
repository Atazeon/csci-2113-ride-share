public class Rider extends User {
    public Rider(String name, double rating) {
        super(name, rating);
    }

    public Rider(int id, String name, double rating) {
        super(id, name, rating);
    }

    public String toString() {
        return "Rider #" + getId() + " " + getName();
    }
}
