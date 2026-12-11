import module java.desktop;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

//represents the drivers main window
public class DriverWindow {
    //refers to the drivers main window
    private final JFrame frame = new JFrame();
    //displays the drivers availability
    private final JLabel availability = new JLabel();
    //displays information about the drivers current ride
    private final JLabel currentRide = new JLabel(" ");
    //displays connection information and error messages
    private final JLabel message = new JLabel("Connected.");
    //button to request a change in the drivers availability
    private final JButton toggle = new JButton();
    //button to request to claim the selected open ride
    private final JButton claim = new JButton("Claim ride");
    //button to request to start the drivers claimed ride
    private final JButton start = new JButton("Start ride");
    //button to request to complete the drivers ride in progress
    private final JButton complete = new JButton("Complete ride");
    //button to rate the rider of the selected completed ride
    private final JButton rate = new JButton("Rate rider");
    //holds the column names and row data for the open rides table
    private final DefaultTableModel openRows = tableModel(new String[]{"Ride Id", "Rider name", "Rider rating",
            "Pickup", "Destination", "Miles", "Fare"});
    //holds the column names and row data for the completed rides table
    private final DefaultTableModel doneRows = tableModel(new String[]{"Ride Id", "Rider name", "Pickup", "Destination"});
    //displays the open rides stored in openRows
    private final JTable openTable = new JTable(openRows);
    //displays the completed rides in doneRows
    private final JTable doneTable = new JTable(doneRows);
    //keeps track of if the app is connected to the server
    private boolean connected = true;
    //stores the drivers availability last reported by the server
    private boolean available;
    //stores the current rides state or an empty string if there is no current ride
    private String currentState = "";

    //creates an empty table model with the given columns and cells that cannot be edited
    private static DefaultTableModel tableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            //prevents users from editing table cells
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }
    
    //constructor builds the drivers main window and sets up its buttons and listeners
    public DriverWindow(MessageListener sender, Runnable close) {
        JPanel top = new JPanel();
        top.add(availability); top.add(toggle); top.add(start); top.add(complete);
        frame.add(top, BorderLayout.PAGE_START);
        JPanel openPanel = new JPanel(new BorderLayout());
        openPanel.setBorder(BorderFactory.createTitledBorder("Open rides"));
        openPanel.add(new JScrollPane(openTable), BorderLayout.CENTER);
        openPanel.add(claim, BorderLayout.PAGE_END);
        JPanel donePanel = new JPanel(new BorderLayout());
        donePanel.setBorder(BorderFactory.createTitledBorder("Completed rides, newest first"));
        donePanel.add(new JScrollPane(doneTable), BorderLayout.CENTER);
        donePanel.add(rate, BorderLayout.PAGE_END);
        JPanel tables = new JPanel(new GridLayout(2, 1));
        tables.add(openPanel); tables.add(donePanel);
        JPanel center = new JPanel(new BorderLayout());
        currentRide.setBorder(BorderFactory.createTitledBorder("Current ride"));
        center.add(currentRide, BorderLayout.PAGE_START);
        center.add(tables, BorderLayout.CENTER);
        frame.add(center, BorderLayout.CENTER);
        frame.add(message, BorderLayout.PAGE_END);
        openTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        doneTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        openTable.getSelectionModel().addListSelectionListener(event -> updateButtons());
        doneTable.getSelectionModel().addListSelectionListener(event -> updateButtons());
        toggle.addActionListener(event -> sender.messageReceived(available ? "UNAVAILABLE" : "AVAILABLE"));
        claim.addActionListener(event -> {
            int row = openTable.getSelectedRow();
            if (row >= 0) sender.messageReceived("CLAIM," + openRows.getValueAt(row, 0));
        });
        start.addActionListener(event -> sender.messageReceived("START"));
        complete.addActionListener(event -> sender.messageReceived("COMPLETE"));
        rate.addActionListener(event -> {
            int row = doneTable.getSelectedRow();
            if (row < 0) return;
            Object stars = JOptionPane.showInputDialog(frame, "Stars for this rider", "Rate rider",
                    JOptionPane.QUESTION_MESSAGE, null, new Integer[]{1, 2, 3, 4, 5}, 5);
            if (stars != null) sender.messageReceived("RATE," + doneRows.getValueAt(row, 0) + "," + stars);
        });
        frame.setSize(1000, 720);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            //runs the given close action when the user closes the window
            @Override
            public void windowClosing(WindowEvent event) { close.run(); }
        });
        updateButtons();
    }

    //sets the window title with the drivers id and name and shows the window
    public void welcome(String id, String name) {
        frame.setTitle("Driver #" + id + " " + name);
        frame.setVisible(true);
    }

    //updates the availability, current ride, tables, and buttons from the servers status
    public void showStatus(List<String[]> lines) {
        String openSelection = selectedId(openTable);
        String doneSelection = selectedId(doneTable);
        openRows.setRowCount(0);
        doneRows.setRowCount(0);
        currentState = "";
        currentRide.setText(" ");
        for (String[] parts : lines) {
            if (parts[0].equals("AVAILABLE") || parts[0].equals("UNAVAILABLE")) {
                available = parts[0].equals("AVAILABLE");
            } else if (parts[0].equals("CURRENT")) {
                currentState = parts[2];
                currentRide.setText("#" + parts[1] + " " + parts[2].replace('_', ' ') + " | " + parts[3]
                        + " (rating " + rating(parts[4]) + ") | " + parts[5] + " → " + parts[6] + " | Party " + parts[7]);
            } else if (parts[0].equals("RIDE")) {
                openRows.addRow(new Object[]{parts[1], parts[2], rating(parts[3]), parts[4], parts[5], parts[6], parts[7]});
            } else if (parts[0].equals("DONE")) {
                doneRows.addRow(new Object[]{parts[1], parts[2], parts[3], parts[4]});
            }
        }
        availability.setText(available ? "AVAILABLE" : "UNAVAILABLE");
        toggle.setText(available ? "Go unavailable" : "Go available");
        restoreSelection(openTable, openSelection);
        restoreSelection(doneTable, doneSelection);
        message.setText("Connected.");
        updateButtons();
    }

    //return No rating for 0.00 or returns the given rating text
    private String rating(String value) { return value.equals("0.00") ? "No rating" : value; }

    //return the selected rides id or an empty string if no row is selected
    private String selectedId(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? "" : table.getValueAt(row, 0).toString();
    }

    //selects the row with the given ride id if it is still in the table
    private void restoreSelection(JTable table, String id) {
        for (int row = 0; row < table.getRowCount(); row++) {
            if (table.getValueAt(row, 0).toString().equals(id)) table.setRowSelectionInterval(row, row);
        }
    }

    //enables or disables buttons based on the connection, availability, current ride, and selected rows
    private void updateButtons() {
        toggle.setEnabled(connected);
        claim.setEnabled(connected && available && currentState.isEmpty() && openTable.getSelectedRow() >= 0);
        start.setEnabled(connected && currentState.equals("CLAIMED"));
        complete.setEnabled(connected && currentState.equals("IN_PROGRESS"));
        rate.setEnabled(connected && doneTable.getSelectedRow() >= 0);
    }

    //displays the given error message
    public void showError(String text) { message.setText(text); }
    //marks the window as disconnected, displays Disconnected, and disables action buttons
    public void disconnected() {
        connected = false;
        message.setText("Disconnected.");
        updateButtons();
    }
    //closes the drivers main window and releases its window resources
    public void dispose() { frame.dispose(); }
}
