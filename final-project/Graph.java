import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

//stores zones and connections and finds the shortest distances between zones
public class Graph {
    //stores unique zone names in the order they were added
    private Set<String> zones = new LinkedHashSet<String>();
    //stores each edge and its distance in miles
    private Map<Edge, Integer> graph = new HashMap<Edge, Integer>();

    //adds both zones and stores the distance between them in both directions
    public void addEdge(String a, String b, int distance) {
        zones.add(a);
        zones.add(b);
        graph.put(new Edge(a, b), distance);
        graph.put(new Edge(b, a), distance);
    }

    //returns whether a direct connection exists between two zones
    public boolean hasEdge(String a, String b) {
        return graph.containsKey(new Edge(a, b));
    }

    //returns the direct distance between two zones or throws an error if no edge exists
    public int getDistance(String a, String b) {
        Integer distance = graph.get(new Edge(a, b));
        if (distance == null) {
            throw new IllegalArgumentException("No edge: " + a + " - " + b);
        }
        return distance;
    }

    //returns whether the graph contains the given zone
    public boolean hasZone(String zone) {
        return zones.contains(zone);
    }

    //returns the set of zone names
    public Set<String> getZones() {
        return zones;
    }

    //returns a lis containing each connection between different zones once
    public List<Edge> getEdges() {
        List<String> zoneList = new ArrayList<String>(zones);
        List<Edge> edges = new ArrayList<Edge>();
        for (int i = 0; i < zoneList.size(); i++) {
            for (int j = i + 1; j < zoneList.size(); j++) {
                if (hasEdge(zoneList.get(i), zoneList.get(j))) {
                    edges.add(new Edge(zoneList.get(i), zoneList.get(j)));
                }
            }
        }
        return edges;
    }

    
    //finds the shortest distance between two zones or throws an error if a zone or route does not exist
    public int shortestDistance(String a, String b) {
        if (!hasZone(a)) {
            throw new IllegalArgumentException("Invalid zone: " + a);
        }
        if (!hasZone(b)) {
            throw new IllegalArgumentException("Invalid zone: " + b);
        }
        Map<String, Integer> best = new HashMap<String, Integer>();  
        Set<String> done = new HashSet<String>();                    
        PriorityQueue<ZoneMiles> queue = new PriorityQueue<ZoneMiles>();
        best.put(a, 0);
        queue.add(new ZoneMiles(a, 0));
        while (!queue.isEmpty() && !done.contains(b)) {
            ZoneMiles closest = queue.poll();
            String zone = closest.getZone();
            
            if (!done.contains(zone)) {
                done.add(zone);
                for (String next : zones) {
                    if (!done.contains(next) && hasEdge(zone, next)) {
                        int miles = closest.getMiles() + getDistance(zone, next);
                        if (!best.containsKey(next) || miles < best.get(next)) {
                            best.put(next, miles);
                            queue.add(new ZoneMiles(next, miles));
                        }
                    }
                }
            }
        }
        if (!done.contains(b)) {
            throw new IllegalArgumentException("No route from " + a + " to " + b);
        }
        return best.get(b);
    }
}
