//defines a callback for handling a text message
public interface MessageListener {
    //handles a text message using the behavior supplied by the implementation
    void messageReceived(String message);
}
