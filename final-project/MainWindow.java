import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

//represents the servers main window
public class MainWindow extends JFrame {
    //button to save driver and rider data
    private final JButton save = new JButton("Save");
    //displays the progress and result of saving
    private final JLabel saveStatus = new JLabel("Ready.");
    //refers to the tab displaying all rides
    private final RidesTab ridesTab;
    //refers to the panel that displays the zone map and driver location
    private final MapPanel map;
    //holds the column names and row data for the drivers table
    private final DefaultTableModel drivers = tableModel(new String[]{"Id", "Name", "Zone", "Status", "Vehicle", "Rating"});
    //holds the column names and row data for the riders table
    private final DefaultTableModel riders = tableModel(new String[]{"Id", "Name", "Rating"});
    //text field for the riders name during sign up
    private final JTextField riderName = new JTextField(15);
    //text field for the drivers name during sign up
    private final JTextField driverName = new JTextField(15);
    //text field for the drivers vehicle plate 
    private final JTextField plate = new JTextField(15);
    //text field for the number of seats in the vehicle
    private final JTextField seats = new JTextField(15);
    //dropdown for selecting the drivers starting zone
    private final JComboBox<String> zone;
    //checkbox for whether the drivers vehicle is a luxury vehicle
    private final JCheckBox luxury = new JCheckBox();
    //button to sign up a rider using the form values
    private final JButton signUpRider = new JButton("Sign up rider");
    //button to sign up a driver using the form values
    private final JButton signUpDriver = new JButton("Sign up driver");

    //creates an empty table model with the given columns and cells that cannot be edited
    private static DefaultTableModel tableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            //prevents users from editing table cells
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    //constructor builds and shows the server window with the map, tabs, forms, and save controls
    public MainWindow(RideShare rideShare) {
        super("RideShare Dispatch");
        setSize(1350, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        JPanel controls = new JPanel();
        controls.add(save);
        add(controls, BorderLayout.PAGE_START);
        add(saveStatus, BorderLayout.PAGE_END);
        map = new MapPanel(rideShare);
        add(map, BorderLayout.CENTER);
        zone = new JComboBox<>(rideShare.getGraph().getZones().toArray(new String[0]));
        JTabbedPane tabs = new JTabbedPane();
        tabs.setPreferredSize(new Dimension(780, 0));
        JPanel driverTab = new JPanel(new BorderLayout());
        driverTab.add(new JScrollPane(new JTable(drivers)), BorderLayout.CENTER);
        JPanel driverForm = new JPanel(new GridLayout(0, 2));
        driverForm.add(new JLabel("Name"));
        driverForm.add(driverName);
        driverForm.add(new JLabel("Zone"));
        driverForm.add(zone);
        driverForm.add(new JLabel("Plate"));
        driverForm.add(plate);
        driverForm.add(new JLabel("Seats"));
        driverForm.add(seats);
        driverForm.add(new JLabel("Luxury"));
        driverForm.add(luxury);
        JPanel driverBottom = new JPanel(new BorderLayout());
        driverBottom.add(driverForm, BorderLayout.CENTER);
        driverBottom.add(signUpDriver, BorderLayout.PAGE_END);
        driverTab.add(driverBottom, BorderLayout.PAGE_END);
        JPanel riderTab = new JPanel(new BorderLayout());
        riderTab.add(new JScrollPane(new JTable(riders)), BorderLayout.CENTER);
        JPanel riderForm = new JPanel();
        riderForm.add(new JLabel("Name"));
        riderForm.add(riderName);
        riderForm.add(signUpRider);
        riderTab.add(riderForm, BorderLayout.PAGE_END);
        tabs.addTab("Drivers", driverTab);
        tabs.addTab("Riders", riderTab);
        ridesTab = new RidesTab();
        tabs.addTab("Rides", ridesTab);
        add(tabs, BorderLayout.LINE_END);
        setVisible(true);
    }

    //updates the driver, rider, and ride tables and request a map redraw using the current server data
    public void showRideShare(RideShare rideShare) {
        synchronized (rideShare) {
            drivers.setRowCount(0);
            for (Driver driver : rideShare.allDrivers()) {
                drivers.addRow(new Object[]{driver.getId(), driver.getName(), driver.getZone(),
                        driver.isAvailable() ? "AVAILABLE" : "UNAVAILABLE", driver.getVehicle(), ratingText(driver.getRating())});
            }
            riders.setRowCount(0);
            for (Rider rider : rideShare.allRiders()) {
                riders.addRow(new Object[]{rider.getId(), rider.getName(), ratingText(rider.getRating())});
            }
            ridesTab.showRides(rideShare);
            map.repaint();
        }
    }

    //registers the listener for the sign up rider button
    public void onSignUpRider(ActionListener listener) { signUpRider.addActionListener(listener); }
    //returns the name entered in the rider sign up form
    public String getRiderFormName() { return riderName.getText(); }
    //clears the rider sign up form
    public void clearRiderForm() { riderName.setText(""); }
    //registers the listener for the sign up driver button
    public void onSignUpDriver(ActionListener listener) { signUpDriver.addActionListener(listener); }
    //returns the name entered in the driver sign up form
    public String getDriverFormName() { return driverName.getText(); }
    //returns the zone selected in the driver sign up form
    public String getDriverFormZone() { return (String) zone.getSelectedItem(); }
    //returns the plate entered in the driver sign up form
    public String getDriverFormPlate() { return plate.getText(); }
    //returns the number of seats entered in the driver sign up form as text
    public String getDriverFormSeats() { return seats.getText(); }
    //returns whether the luxury checkbox is checked
    public boolean isDriverFormLuxuryChecked() { return luxury.isSelected(); }

    //clears the driver name, plate, seats, and luxury status
    public void clearDriverForm() {
        driverName.setText("");
        plate.setText("");
        seats.setText("");
        luxury.setSelected(false);
    }

    //displays the given error message in the error dialog
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    //registers the listener for the save button
    public void onSave(ActionListener listener) { save.addActionListener(listener); }
    //enables/disables the save button
    public void setSaveEnabled(boolean enabled) { save.setEnabled(enabled); }
    //displays the given save status message
    public void showSaveStatus(String message) { saveStatus.setText(message); }
    //returns the rides tab
    public RidesTab getRidesTab() { return ridesTab; }
    //returns no rating for zero or formats the rating with two decimal places
    private String ratingText(double rating) {
        return rating == 0 ? "No rating" : String.format(java.util.Locale.US, "%.2f", rating);
    }
}
