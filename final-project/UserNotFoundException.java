//represents an error when no driver or rider has the requested id
public class UserNotFoundException extends Exception {
    //constructor passes the error message to the parent exception class
    public UserNotFoundException(String message) {
        super(message);
    }
}
