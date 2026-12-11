import module java.desktop;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

//represents the riders main window
public class RiderWindow {
    //refers to the riders main window
    private final JFrame frame = new JFrame();
    //dropdown for selecting the type of ride to request
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Standard", "XL", "Luxury"});
    //dropdown for selecting the pickup zone sent by the server
    private final JComboBox<String> pickup = new JComboBox<>();
    //dropdown for selecting the destination zone sent by the server
    private final JComboBox<String> destination = new JComboBox<>();
    //text field for the number of passengers requesting a ride
    private final JTextField party = new JTextField(8);
    //button to request a ride using the form values
    private final JButton request = new JButton("Request ride");
    //button to rate the driver of the selected completed ride
    private final JButton rate = new JButton("Rate driver");
    //displays information about the riders current ride
    private final JTextArea currentRide = new JTextArea(3, 60);
    //displays connection information and error messages
    private final JLabel message = new JLabel("Connected.");
    //holds the column names and row data for the riders rides table
    private final DefaultTableModel rows = new DefaultTableModel(new String[]{"Ride Id", "Type", "Pickup",
            "Destination", "Driver", "Miles", "Fare", "State"}, 0) {
        //prevents users from editing table cells
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    //displays the rides stored in rows
    private final JTable table = new JTable(rows);
    //keeps track of if the app is connected to the server
    private boolean connected = true;
    //keeps track of if the rider has an active ride according to the latest server status
    private boolean active;

    //constructor builds the riders main window and sets up its buttons and listeners
    public RiderWindow(MessageListener sender, Runnable close) {
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Request a ride"));
        form.add(new JLabel("Ride type")); form.add(type);
        form.add(new JLabel("Pickup zone")); form.add(pickup);
        form.add(new JLabel("Destination zone")); form.add(destination);
        form.add(new JLabel("Party size")); form.add(party);
        form.add(new JLabel(" ")); form.add(request);
        frame.add(form, BorderLayout.PAGE_START);
        currentRide.setEditable(false);
        currentRide.setLineWrap(true);
        currentRide.setWrapStyleWord(true);
        currentRide.setBorder(BorderFactory.createTitledBorder("Current ride"));
        JPanel center = new JPanel(new BorderLayout());
        center.add(currentRide, BorderLayout.PAGE_START);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(rate, BorderLayout.PAGE_END);
        frame.add(center, BorderLayout.CENTER);
        frame.add(message, BorderLayout.PAGE_END);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> updateButtons());
        request.addActionListener(event -> sender.messageReceived("REQUEST," + type.getSelectedItem()
                + "," + pickup.getSelectedItem() + "," + destination.getSelectedItem() + "," + party.getText().trim()));
        rate.addActionListener(event -> {
            int row = table.getSelectedRow();
            if (row < 0 || !rows.getValueAt(row, 7).equals("COMPLETED")) return;
            Object stars = JOptionPane.showInputDialog(frame, "Stars for this driver", "Rate driver",
                    JOptionPane.QUESTION_MESSAGE, null, new Integer[]{1, 2, 3, 4, 5}, 5);
            if (stars != null) sender.messageReceived("RATE," + rows.getValueAt(row, 0) + "," + stars);
        });
        frame.setSize(1000, 700);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            //runs the given close action when the user closes the window
            @Override
            public void windowClosing(WindowEvent event) { close.run(); }
        });
        //enables or disables the form and buttons based on the connection, active ride, and selected row
        updateButtons();
    }

    //sets the window title with the riders id and name and shows the window
    public void welcome(String id, String name) {
        frame.setTitle("Rider #" + id + " " + name);
        frame.setVisible(true);
    }

    //fills the pickup and destination dropdowns using the zone names sent by the server
    public void showZones(String[] zones) {
        pickup.removeAllItems();
        destination.removeAllItems();
        for (int i = 1; i < zones.length; i++) {
            if (!zones[i].isEmpty()) {
                pickup.addItem(zones[i]);
                destination.addItem(zones[i]);
            }
        }
        //enables or disables the form and buttons based on the connection, active ride, and selected row
        updateButtons();
    }

    //updates the rides table and current ride from the servers status and updates the buttons
    public void showStatus(List<String[]> lines) {
        int selected = table.getSelectedRow();
        String selectedId = selected < 0 ? "" : rows.getValueAt(selected, 0).toString();
        rows.setRowCount(0);
        active = false;
        currentRide.setText("");
        for (String[] parts : lines) {
            if (!parts[0].equals("RIDE")) continue;
            rows.addRow(new Object[]{parts[1], parts[3], parts[4], parts[5], parts[9], parts[7], parts[8],
                    parts[2].replace('_', ' ')});
            if (!parts[2].equals("COMPLETED")) {
                active = true;
                String text = "#" + parts[1] + " " + parts[2].replace('_', ' ') + " | " + parts[3]
                        + " | " + parts[4] + " → " + parts[5] + " | Party " + parts[6] + " | Fare $" + parts[8];
                if (!parts[9].equals("-")) {
                    text += "\nDriver: " + parts[9] + " | Rating: "
                            + (parts[10].equals("0.00") ? "No rating" : parts[10]) + " | Plate: " + parts[11];
                }
                currentRide.setText(text);
            }
        }
        for (int row = 0; row < rows.getRowCount(); row++) {
            if (rows.getValueAt(row, 0).toString().equals(selectedId)) table.setRowSelectionInterval(row, row);
        }
        message.setText("Connected.");
        //enables or disables the form and buttons based on the connection, active ride, and selected row
        updateButtons();
    }

    //enables or disables the form and buttons based on the connection, active ride, and selected row
    private void updateButtons() {
        boolean canRequest = connected && !active && pickup.getItemCount() > 0;
        type.setEnabled(canRequest);
        pickup.setEnabled(canRequest);
        destination.setEnabled(canRequest);
        party.setEnabled(canRequest);
        request.setEnabled(canRequest);
        int row = table.getSelectedRow();
        rate.setEnabled(connected && row >= 0 && rows.getValueAt(row, 7).equals("COMPLETED"));
    }

    //displays the given error message
    public void showError(String text) { message.setText(text); }
    //marks the window as disconnected, displays Disconnected, and disables the action buttons
    public void disconnected() {
        connected = false;
        message.setText("Disconnected.");
        //enables or disables the form and buttons based on the connection, active ride, and selected row
        updateButtons();
    }
    //closes the riders main window and releases its window resources
    public void dispose() { frame.dispose(); }
}
