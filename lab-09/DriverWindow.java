import module java.desktop;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class DriverWindow {
    private final JFrame loginFrame = new JFrame("Driver login");
    private final JTextField id = new JTextField(12);
    private final JButton login = new JButton("Log in");
    private final JLabel message = new JLabel("Enter your driver id or sign up.");
    private final JDialog signup = new JDialog(loginFrame, "Driver sign-up");
    private final JTextField name = new JTextField(15);
    private final JTextField zone = new JTextField(15);
    private final JTextField plate = new JTextField(15);
    private final JTextField seats = new JTextField(15);
    private final JCheckBox luxury = new JCheckBox();
    private final JButton submit = new JButton("Sign up");
    private final JLabel signupMessage = new JLabel(" ");
    private final JFrame mainFrame = new JFrame();
    private final JLabel availability = new JLabel();
    private final JButton toggle = new JButton();
    private final JLabel connectionStatus = new JLabel("Connected.");
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Id", "Type", "Rider", "Pickup", "Dropoff", "Party", "Miles to pickup"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    public DriverWindow(Runnable close) {
        JPanel loginFields = new JPanel();
        loginFields.add(new JLabel("Driver id"));
        loginFields.add(id);
        loginFields.add(login);
        JButton openSignup = new JButton("Sign up");
        loginFields.add(openSignup);
        openSignup.addActionListener(event -> signup.setVisible(true));
        loginFrame.add(loginFields, BorderLayout.CENTER);
        loginFrame.add(message, BorderLayout.PAGE_END);
        loginFrame.pack();
        loginFrame.setLocationRelativeTo(null);
        JPanel fields = new JPanel(new GridLayout(0, 2));
        fields.add(new JLabel("Name")); fields.add(name);
        fields.add(new JLabel("Zone")); fields.add(zone);
        fields.add(new JLabel("Plate")); fields.add(plate);
        fields.add(new JLabel("Seats")); fields.add(seats);
        fields.add(new JLabel("Luxury")); fields.add(luxury);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(submit, BorderLayout.CENTER);
        bottom.add(signupMessage, BorderLayout.PAGE_END);
        signup.add(fields, BorderLayout.CENTER);
        signup.add(bottom, BorderLayout.PAGE_END);
        signup.pack();
        signup.setLocationRelativeTo(loginFrame);
        mainFrame.add(new JScrollPane(new JTable(rows)), BorderLayout.CENTER);
        JPanel controls = new JPanel();
        controls.add(availability);
        controls.add(toggle);
        controls.add(connectionStatus);
        mainFrame.add(controls, BorderLayout.PAGE_END);
        mainFrame.setSize(850, 450);
        mainFrame.setLocationRelativeTo(null);
        WindowAdapter closing = new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                close.run();
                signup.dispose();
                loginFrame.dispose();
                mainFrame.dispose();
            }
        };
        loginFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        mainFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        loginFrame.addWindowListener(closing);
        mainFrame.addWindowListener(closing);
        loginFrame.setVisible(true);
    }

    public void onLogin(ActionListener listener) { login.addActionListener(listener); }
    public void onSignUp(ActionListener listener) { submit.addActionListener(listener); }
    public void onAvailability(ActionListener listener) { toggle.addActionListener(listener); }
    public String getLoginId() { return id.getText(); }
    public String getSignupRequest() {
        return "SIGNUP," + name.getText() + "," + zone.getText() + "," + plate.getText()
                + "," + seats.getText() + "," + luxury.isSelected();
    }
    public void showError(String text) {
        message.setText(text);
        signupMessage.setText(text);
        connectionStatus.setText(text);
    }
    public void welcome(String driverId, String driverName) {
        signup.dispose();
        loginFrame.dispose();
        mainFrame.setTitle("Driver #" + driverId + " " + driverName);
        mainFrame.setVisible(true);
    }
    public void clearRides() { rows.setRowCount(0); }
    public void showRide(String[] parts) {
        rows.addRow(new Object[]{parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]});
    }
    public void showAvailability(boolean available) {
        availability.setText(available ? "AVAILABLE" : "UNAVAILABLE");
        toggle.setText(available ? "Go unavailable" : "Go available");
    }
    public void disconnected() {
        showError("Disconnected.");
        login.setEnabled(false);
        submit.setEnabled(false);
        toggle.setEnabled(false);
    }
}
