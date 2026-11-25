import java.io.PrintWriter;

public class DriverSession {
    private final Driver driver;
    private final PrintWriter out;

    public DriverSession(Driver driver, PrintWriter out) {
        this.driver = driver;
        this.out = out;
    }

    public Driver getDriver() { return driver; }
    public PrintWriter getOut() { return out; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof DriverSession)) return false;
        DriverSession session = (DriverSession) other;
        return driver.getId() == session.driver.getId();
    }

    @Override
    public int hashCode() { return Integer.hashCode(driver.getId()); }
}
