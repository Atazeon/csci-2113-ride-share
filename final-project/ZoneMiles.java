
//stores a zone and the distance to reach it so the shortest distance can be checked first
public class ZoneMiles implements Comparable<ZoneMiles> {
    //stores the zone name
    private final String zone;
    //stores the distance to reach this zone
    private final int miles;

    //constructor sets the zone name and miles
    public ZoneMiles(String zone, int miles) {
        this.zone = zone;
        this.miles = miles;
    }

    //returns the zone name
    public String getZone() {
        return zone;
    }

    //returns the distance to reach this zone
    public int getMiles() {
        return miles;
    }

    //compares the miles so the priority queue takes the shortest distance first
    @Override
    public int compareTo(ZoneMiles other) {
        return Integer.compare(miles, other.miles);
    }
}
