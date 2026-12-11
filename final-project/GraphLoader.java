import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
//reads a zone file and builds a graph from its contents
public class GraphLoader{
    //reads the zone file and returns a graph or throws an error if the file cannot be read or has an invalid line
    public static Graph load(Path file) throws IOException{
        Graph graph = new Graph();
        List<String> lines = Files.readAllLines(file);
        for(int i = 0;i<lines.size(); i++){
            String line = lines.get(i);
            if(line.isBlank()){
                continue;
            }
            String[] parts = line.split(",", -1);
            String error = "Line " + (i + 1);

            if (parts.length != 3) {
                throw new IllegalArgumentException(error);
            }

            String firstZone = parts[0].trim();
            String secondZone = parts[1].trim();

            if (firstZone.isEmpty() || secondZone.isEmpty()) {
                throw new IllegalArgumentException(error);
            }

            int miles;
            try {
                miles = Integer.parseInt(parts[2].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(error);
            }

            graph.addEdge(firstZone, secondZone, miles);
        }
        return graph;
    }
}
