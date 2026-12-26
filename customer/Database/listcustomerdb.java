package customer.Database;

import home.Database.homedb;

import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class listcustomerdb {

    public listcustomerdb(DefaultTableModel model) throws SQLException {
        model.setRowCount(0);
        ensureTable();
        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(
                     "select customer_id, name, address, gstin, phone from customer");
             ResultSet rs = query.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[] { rs.getObject("customer_id"), rs.getString("name"),
                        rs.getString("address"), rs.getString("gstin"), rs.getObject("phone") });
            }
        }
    }

    public listcustomerdb(DefaultTableModel model, String name, String address,
            Long phone, String gstin) throws SQLException {

        model.setRowCount(0);
        ensureTable();

        StringBuilder queryText = new StringBuilder(
                "select customer_id, name, address, gstin, phone from customer where 1=1");
        java.util.ArrayList<Object> parameters = new java.util.ArrayList<>();

        if (name != null && !name.trim().isEmpty()) {
            queryText.append(" and lower(name) like ?");
            parameters.add("%" + name.trim().toLowerCase() + "%");
        }
        if (address != null && !address.trim().isEmpty()) {
            queryText.append(" and lower(address) like ?");
            parameters.add("%" + address.trim().toLowerCase() + "%");
        }
        if (gstin != null && !gstin.trim().isEmpty()) {
            queryText.append(" and lower(gstin) like ?");
            parameters.add("%" + gstin.trim().toLowerCase() + "%");
        }
        if (phone != null) {
            queryText.append(" and phone = ?");
            parameters.add(phone);
        }

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                query.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet rs = query.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] { rs.getObject("customer_id"), rs.getString("name"),
                            rs.getString("address"), rs.getString("gstin"), rs.getObject("phone") });
                }
            }
        }
    }

    private static void ensureTable() throws SQLException {
        newcustomerdb.ensureTable();
    }
}
