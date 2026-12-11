import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

//writes server events to a shared log file
public class ServerLog {
    //writes server events to the log file
    private final PrintWriter out;

    //constructor opens the log file for appending with UTF-8 text and automatic flushing
    public ServerLog(String fileName) throws IOException {
        out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(fileName, true), StandardCharsets.UTF_8), true);
    }

    //adds the current time and event to the log file and flushes the line right away
    public synchronized void write(String event) {
        out.println(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + " " + event);
    }
}
