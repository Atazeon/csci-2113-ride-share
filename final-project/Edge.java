import java.util.Objects;

//represents a connection from one zone to another
public class Edge {
    //stores the starting zone of the edge
    private final String start;
    //sotres teh ending zone of the edge
    private final String end;

    //constructor sets the starting and ending zones
    public Edge(String start, String end) {
        this.start = start;
        this.end = end;
    }

    //returns teh starting zone of the edge
    public String getStart() {
        return start;
    }

    //return teh ending zone of the edge
    public String getEnd() {
        return end;
    }

    //checks whether another object is an edge with the same starting and ending zones
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Edge other)) {
            return false;
        }
        return start.equals(other.start) && end.equals(other.end);
    }

    //returns a hash code based on the starting and ending zones
    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    //returns a text description of the edge showing its starting and ending zones
    @Override
    public String toString() {
        return start + " -> " + end;
    }
}
