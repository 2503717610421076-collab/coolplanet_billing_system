package customer.Database;

import home.Database.homedb;

import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class deletecustomerdb {

    public deletecustomerdb(DefaultTableModel model, String name) throws SQLException {
        model.setRowCount(0);
        newcustomerdb.ensureTable();

        String queryText = "select customer_id, name, address, gstin, phone from customer where 1=1";
        if (name != null && !name.trim().isEmpty()) {
            queryText += " and lower(name) like ?";
        }

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText)) {
            if (name != null && !name.trim().isEmpty()) {
                query.setString(1, "%" + name.trim().toLowerCase() + "%");
            }
            try (ResultSet rs = query.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] { rs.getObject("customer_id"), rs.getString("name"),
                            rs.getString("address"), rs.getString("gstin"), rs.getObject("phone") });
                }
            }
        }
    }

    public static void deleteCustomer(Long customerId) throws SQLException {
        newcustomerdb.ensureTable();
        if (customerId == null) {
            throw new SQLException("Customer ID is required to delete a customer");
        }

        try (Connection con = homedb.getConnection();
             PreparedStatement delete = con.prepareStatement(
                     "delete from customer where customer_id = ?")) {
            delete.setLong(1, customerId);
            if (delete.executeUpdate() == 0) {
                throw new SQLException("Customer ID was not found");
            }
        }
    }
}
