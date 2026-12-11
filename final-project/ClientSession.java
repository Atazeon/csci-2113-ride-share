import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

//stores one clients session and sends queued messages to that client
public class ClientSession {
    //servers network connection to client to send and receive data
    private final Socket socket;
    //identifies the type of client connected(true if driver)
    private final boolean driverClient;
    //refers to the shared object that writes server events to the log file
    private final ServerLog log;
    //holds messages waiting to be sent to the client
    private final List<String> outgoing = new ArrayList<>();
    //keeps track of if this connection is closed or not
    private boolean closed;
    //refers to the driver or rider logged in on this connection
    private User user;

    //constructor sets socket, driverClient, and log
    public ClientSession(Socket socket, boolean driverClient, ServerLog log) {
        this.socket = socket;
        this.driverClient = driverClient;
        this.log = log;
    }

    //returns whether this session belongs to a driver client
    public boolean isDriverClient() { return driverClient; }
    //returns the user
    public User getUser() { return user; }
    //sets the user logged in on this connection
    public void setUser(User user) { this.user = user; }

    //adds a message to the outgoing list and then wakes the sending thread
    public synchronized void send(String message) {
        if (!closed) {
            outgoing.add(message);
            notifyAll();
        }
    }

    //combines the lines into one message with newlines and adds it to the outgoing list
    public void sendLines(List<String> lines) {
        StringBuilder message = new StringBuilder();
        for (String line : lines) message.append(line).append('\n');
        send(message.toString());
    }

    //removes the oldest message from the outgoing list and returns it
    private synchronized String nextMessage() throws InterruptedException {
        while (outgoing.isEmpty() && !closed) wait();
        if (closed) return null;
        return outgoing.remove(0);
    }

    //sends queued messages to the client on a background thread
    public void writeMessages() {
        try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(
                socket.getOutputStream(), StandardCharsets.UTF_8))) {
            String message;
            while ((message = nextMessage()) != null) {
                out.write(message);
                if (!message.endsWith("\n")) out.newLine();
                out.flush();
            }
        } catch (IOException e) {
            log.write("Send error: " + socket.getRemoteSocketAddress() + " " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            close();
        }
    }

    //closes the connection
    public void close() {
        synchronized (this) {
            if (closed) return;
            closed = true;
            notifyAll();
        }
        try {
            socket.close();
        } catch (IOException e) {
            log.write("Close error: " + e.getMessage());
        }
    }
}
