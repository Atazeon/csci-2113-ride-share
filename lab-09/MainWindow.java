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

public class MainWindow extends JFrame {
    private final JButton save = new JButton("Save");
    private final JLabel saveStatus = new JLabel("Ready.");
    private final RidesTab ridesTab;
    private final MapPanel map;
    private final DefaultTableModel drivers = tableModel(new String[]{"Id", "Name", "Zone", "Status", "Vehicle"});
    private final DefaultTableModel riders = tableModel(new String[]{"Id", "Name"});
    private final JTextField riderName = new JTextField(15);
    private final JTextField driverName = new JTextField(15);
    private final JTextField plate = new JTextField(15);
    private final JTextField seats = new JTextField(15);
    private final JComboBox<String> zone;
    private final JCheckBox luxury = new JCheckBox();
    private final JButton signUpRider = new JButton("Sign up rider");
    private final JButton signUpDriver = new JButton("Sign up driver");

    private static DefaultTableModel tableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public MainWindow(RideShare rideShare) {
        super("RideShare Dispatch");
        setSize(1100, 650);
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
        tabs.setPreferredSize(new Dimension(460, 0));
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
        ridesTab = new RidesTab(rideShare.getGraph().getZones());
        tabs.addTab("Rides", ridesTab);
        add(tabs, BorderLayout.LINE_END);
        setVisible(true);
    }

    public void showRideShare(RideShare rideShare) {
        drivers.setRowCount(0);
        for (Driver driver : rideShare.allDrivers()) {
            drivers.addRow(new Object[]{driver.getId(), driver.getName(), driver.getZone(),
                    driver.isAvailable() ? "AVAILABLE" : "UNAVAILABLE", driver.getVehicle()});
        }
        riders.setRowCount(0);
        for (Rider rider : rideShare.allRiders()) {
            riders.addRow(new Object[]{rider.getId(), rider.getName()});
        }
        ridesTab.showRides(rideShare.openRides());
        map.repaint();
    }

    public void onSignUpRider(ActionListener listener) { signUpRider.addActionListener(listener); }
    public String getRiderFormName() { return riderName.getText(); }
    public void clearRiderForm() { riderName.setText(""); }
    public void onSignUpDriver(ActionListener listener) { signUpDriver.addActionListener(listener); }
    public String getDriverFormName() { return driverName.getText(); }
    public String getDriverFormZone() { return (String) zone.getSelectedItem(); }
    public String getDriverFormPlate() { return plate.getText(); }
    public String getDriverFormSeats() { return seats.getText(); }
    public boolean isDriverFormLuxuryChecked() { return luxury.isSelected(); }

    public void clearDriverForm() {
        driverName.setText("");
        plate.setText("");
        seats.setText("");
        luxury.setSelected(false);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    public void onSave(ActionListener listener) { save.addActionListener(listener); }
    public void setSaveEnabled(boolean enabled) { save.setEnabled(enabled); }
    public void showSaveStatus(String message) { saveStatus.setText(message); }
    public RidesTab getRidesTab() { return ridesTab; }
}
