
public class ZoneMiles implements Comparable<ZoneMiles> {
    private final String zone;
    private final int miles;

    public ZoneMiles(String zone, int miles) {
        this.zone = zone;
        this.miles = miles;
    }

    public String getZone() {
        return zone;
    }

    public int getMiles() {
        return miles;
    }

    @Override
    public int compareTo(ZoneMiles other) {
        return Integer.compare(miles, other.miles);
    }
}
