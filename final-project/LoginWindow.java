import module java.desktop;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

//builds the login window and sign up dialog for a driver or rider
public class LoginWindow {
    //refers to the login window
    private final JFrame frame;
    //refers to the signup dialog
    private final JDialog signup;
    //text field for users login id
    private final JTextField id = new JTextField(12);
    //text field for users name during sign up
    private final JTextField name = new JTextField(15);
    //text field for the drivers starting zone
    private final JTextField zone = new JTextField(15);
    //text field for the drivers vehicle plate
    private final JTextField plate = new JTextField(15);
    //text field for the vehicles seat count
    private final JTextField seats = new JTextField(15);
    //checkbox for whether the vehicle is a luxury or not
    private final JCheckBox luxury = new JCheckBox();
    //button to submit a login request
    private final JButton login = new JButton("Log in");
    //button to open sign up dialog
    private final JButton openSignup = new JButton("Sign up");
    //button to submit a sign up request
    private final JButton submit = new JButton("Sign up");
    //displays instructions and errors in the login window
    private final JLabel message = new JLabel("Enter your id or sign up.");
    //displays errors in the sign up dialog
    private final JLabel signupMessage = new JLabel(" ");

    //constructor builds the login window and sign up dialog for a driver or rider and sets up their listeners
    public LoginWindow(boolean driver, MessageListener sender, Runnable close) {
        String role = driver ? "Driver" : "Rider";
        frame = new JFrame(role + " login");
        signup = new JDialog(frame, role + " sign-up");
        JPanel fields = new JPanel();
        fields.add(new JLabel(role + " id"));
        fields.add(id);
        fields.add(login);
        fields.add(openSignup);
        frame.add(fields, BorderLayout.CENTER);
        frame.add(message, BorderLayout.PAGE_END);
        frame.pack();
        frame.setLocationRelativeTo(null);
        JPanel signupFields = new JPanel(new GridLayout(0, 2, 6, 6));
        signupFields.add(new JLabel("Name")); signupFields.add(name);
        if (driver) {
            signupFields.add(new JLabel("Zone")); signupFields.add(zone);
            signupFields.add(new JLabel("Plate")); signupFields.add(plate);
            signupFields.add(new JLabel("Seats")); signupFields.add(seats);
            signupFields.add(new JLabel("Luxury")); signupFields.add(luxury);
        }
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(submit, BorderLayout.CENTER);
        bottom.add(signupMessage, BorderLayout.PAGE_END);
        signup.add(signupFields, BorderLayout.CENTER);
        signup.add(bottom, BorderLayout.PAGE_END);
        signup.pack();
        signup.setLocationRelativeTo(frame);
        login.addActionListener(event -> sender.messageReceived("LOGIN," + id.getText().trim()));
        openSignup.addActionListener(event -> signup.setVisible(true));
        submit.addActionListener(event -> {
            String request = "SIGNUP," + name.getText();
            if (driver) request += "," + zone.getText().trim() + "," + plate.getText()
                    + "," + seats.getText().trim() + "," + luxury.isSelected();
            sender.messageReceived(request);
        });
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            //runs the given close action when the user closes the window
            @Override
            public void windowClosing(WindowEvent event) { close.run(); }
        });
        frame.setVisible(true);
    }

    //displays the error in both windows and resizes them if they are still displayable
    public void showError(String text) {
        message.setText(text);
        signupMessage.setText(text);
        if (frame.isDisplayable()) frame.pack();
        if (signup.isDisplayable()) signup.pack();
    }

    //displays Disconnected and disables buttons
    public void disconnected() {
        showError("Disconnected.");
        login.setEnabled(false);
        openSignup.setEnabled(false);
        submit.setEnabled(false);
    }

    //closes the sign up dialog and login window and releases their window resources
    public void dispose() {
        signup.dispose();
        frame.dispose();
    }
}
