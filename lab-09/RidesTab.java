import module java.desktop;
import java.util.Collection;
import java.util.List;

/**
 * The Rides tab of the server's window: a table of the open rides, and a form
 * that requests a ride. Provided for Lab 9; do not modify.
 */
public class RidesTab extends JPanel {
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[] {"Id", "Type", "Rider", "Pickup", "Dropoff", "Party"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTextField rider = new JTextField(12);
    private final JComboBox<String> type = new JComboBox<>(new String[] {"Standard", "XL", "Luxury"});
    private final JComboBox<String> pickup = new JComboBox<>();
    private final JComboBox<String> dropoff = new JComboBox<>();
    private final JTextField party = new JTextField(12);
    private final JButton request = new JButton("Request ride");

    public RidesTab(Collection<String> zones) {
        super(new BorderLayout());
        for (String zone : zones) {
            pickup.addItem(zone);
            dropoff.addItem(zone);
        }

        JPanel fields = new JPanel(new GridLayout(0, 2));
        fields.add(new JLabel("Rider id"));
        fields.add(rider);
        fields.add(new JLabel("Type"));
        fields.add(type);
        fields.add(new JLabel("Pickup"));
        fields.add(pickup);
        fields.add(new JLabel("Dropoff"));
        fields.add(dropoff);
        fields.add(new JLabel("Party"));
        fields.add(party);

        JPanel form = new JPanel(new BorderLayout());
        form.add(fields, BorderLayout.CENTER);
        form.add(request, BorderLayout.PAGE_END);

        add(new JScrollPane(new JTable(rows)), BorderLayout.CENTER);
        add(form, BorderLayout.PAGE_END);
    }

    /** Registers the listener on the Request ride button. */
    public void onRequestRide(ActionListener listener) {
        request.addActionListener(listener);
    }

    /** The rider id in the form. Throws IllegalArgumentException if it is not a whole number. */
    public int getRiderId() {
        try {
            return Integer.parseInt(rider.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid rider id: " + rider.getText());
        }
    }

    /** The ride type in the form: Standard, XL, or Luxury. */
    public String getRideType() {
        return (String) type.getSelectedItem();
    }

    /** The pickup zone in the form. */
    public String getPickup() {
        return (String) pickup.getSelectedItem();
    }

    /** The dropoff zone in the form. */
    public String getDropoff() {
        return (String) dropoff.getSelectedItem();
    }

    /** The party size in the form. Throws IllegalArgumentException if it is not a whole number. */
    public int getPartySize() {
        try {
            return Integer.parseInt(party.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid party size: " + party.getText());
        }
    }

    /** Clears the rider id and the party size. */
    public void clearForm() {
        rider.setText("");
        party.setText("");
    }

    /** Shows the rides in the table, in order. */
    public void showRides(List<Ride> rides) {
        rows.setRowCount(0);
        for (Ride ride : rides) {
            rows.addRow(new Object[] {
                ride.getId(), ride.typeName(), ride.getRider().getName(),
                ride.getPickupZone(), ride.getDropoffZone(), ride.getPartySize()
            });
        }
    }
}
