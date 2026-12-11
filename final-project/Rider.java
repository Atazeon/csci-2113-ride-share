//represents a rider who can request rides and receive ratings
public class Rider extends User {
    //constructor creates a rider with a new id or an existing id from a file
    public Rider(String name) { super(name); }
    //constructor creates a rider with a new id or an existing id from a file
    public Rider(int id, String name) { super(id, name); }

    //returns a text description with the riders id and name
    @Override
    public String toString() { return "Rider #" + getId() + " " + getName(); }
}
