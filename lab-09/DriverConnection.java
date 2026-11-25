import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class DriverConnection implements AutoCloseable {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public DriverConnection(String host, int port) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    public void send(String message) { out.println(message); }

    public void listen(MessageListener listener) {
        try {
            String message;
            while ((message = in.readLine()) != null) listener.messageReceived(message);
        } catch (IOException e) {
            listener.messageReceived("ERROR," + e.getMessage());
        } finally {
            listener.messageReceived("Disconnected.");
        }
    }

    @Override
    public void close() throws IOException { socket.close(); }
}
