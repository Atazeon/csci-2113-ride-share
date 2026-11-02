import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
public class GraphLoader{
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
