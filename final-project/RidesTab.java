import java.awt.BorderLayout;
import java.util.Locale;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

//displays all rides in the servers window without a form to create rides
public class RidesTab extends JPanel {
    //holds the column names and row data for the servers rides table
    private final DefaultTableModel rows = new DefaultTableModel(new String[]{"Id", "Type", "State",
            "Rider Name", "Driver Name", "Pickup Zone", "Destination Zone", "Party Size", "Miles", "Fare"}, 0) {
        //prevents users from editing table cells
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    //constructor builds the rides table with a scroll pane and no request form
    public RidesTab() {
        super(new BorderLayout());
        JTable table = new JTable(rows);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setPreferredWidth(100);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    //updates the table with every rides state, users, route, miles, and fare
    public void showRides(RideShare rideShare) {
        rows.setRowCount(0);
        for (Ride ride : rideShare.allRides()) {
            rows.addRow(new Object[]{ride.getId(), ride.typeName(), ride.getState().replace('_', ' '),
                    ride.getRider().getName(), ride.getDriver() == null ? "-" : ride.getDriver().getName(),
                    ride.getPickupZone(), ride.getDropoffZone(), ride.getPartySize(),
                    rideShare.getGraph().shortestDistance(ride.getPickupZone(), ride.getDropoffZone()),
                    String.format(Locale.US, "%.2f", rideShare.fare(ride))});
        }
    }
}
