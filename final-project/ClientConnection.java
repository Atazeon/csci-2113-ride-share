import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

//manages the clients connection to the server and sends and receives messages
public class ClientConnection implements AutoCloseable {
    //clients network connection to server to send and receive data
    private final Socket socket;
    //reads texts sent by the server
    private final BufferedReader in;
    //holds messages waiting to be sent to the server
    private final List<String> outgoing = new ArrayList<>();
    //keeps track of if this connection is closed or not
    private boolean closed;

    //Constructor for ClientConnection, sets the socket and in
    public ClientConnection(String host, int port) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        new Thread(() -> writeMessages()).start();
    }
    //adds a message to the outgoing list and then wakes the sending thread
    public synchronized void send(String message) {
        if (!closed) {
            outgoing.add(message);
            notifyAll();
        }
    }
    //removes the oldest message from the outgoing list and returns it
    private synchronized String nextMessage() throws InterruptedException {
        while (outgoing.isEmpty() && !closed) wait();
        if (closed) return null;
        return outgoing.remove(0);
    }
    //sends queued messages to the server on a background thread
    private void writeMessages() {
        try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(
                socket.getOutputStream(), StandardCharsets.UTF_8))) {
            String message;
            while ((message = nextMessage()) != null) {
                out.write(message);
                out.newLine();
                out.flush();
            }
        } catch (IOException e) {
            System.out.println("Connection send error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            closeQuietly();
        }
    }
    //reads messages from the server one line at a time
    public void listen(MessageListener listener) {
        try {
            String message;
            while ((message = in.readLine()) != null) listener.messageReceived(message);
        } catch (IOException e) {
            synchronized (this) {
                if (!closed) listener.messageReceived("ERROR," + e.getMessage());
            }
        } finally {
            closeQuietly();
            listener.messageReceived("Disconnected.");
        }
    }
    //closes the connection
    @Override
    public void close() throws IOException {
        synchronized (this) {
            if (closed) return;
            closed = true;
            notifyAll();
        }
        socket.close();
    }
    //closes the connection and handles any IOExceptions
    private void closeQuietly() {
        try {
            close();
        } catch (IOException e) {
            System.out.println("Could not close connection: " + e.getMessage());
        }
    }
}
