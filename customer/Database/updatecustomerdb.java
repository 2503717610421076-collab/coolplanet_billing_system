package customer.Database;

import home.Database.homedb;

import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class updatecustomerdb {

    public updatecustomerdb(DefaultTableModel model, String name, String address,
            Long phone, String gstin) throws SQLException {

        model.setRowCount(0);
        newcustomerdb.ensureTable();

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

    public static void updateCustomer(Long customerId, String name, String address,
            Long phone, String gstin) throws SQLException {

        newcustomerdb.ensureTable();
        if (customerId == null) {
            throw new SQLException("Customer ID is required to update a customer");
        }

        String currentName;
        Long currentPhone;
        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(
                     "select name, phone from customer where customer_id = ?")) {
            query.setLong(1, customerId);
            try (ResultSet rs = query.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Customer ID was not found");
                }
                currentName = rs.getString("name");
                currentPhone = rs.getLong("phone");
            }
        }

        String updatedName = name == null || name.trim().isEmpty() ? currentName : name.trim();
        Long updatedPhone = phone == null ? currentPhone : phone;
        if (!updatedName.equalsIgnoreCase(currentName) || !updatedPhone.equals(currentPhone)) {
            newcustomerdb.checkCustomerKey(updatedName, updatedPhone, customerId);
        }

        StringBuilder updateText = new StringBuilder("update customer set ");
        java.util.ArrayList<Object> values = new java.util.ArrayList<>();
        if (name != null && !name.trim().isEmpty()) {
            updateText.append("name = ?, ");
            values.add(name.trim());
        }
        if (address != null && !address.trim().isEmpty()) {
            updateText.append("address = ?, ");
            values.add(address.trim());
        }
        if (phone != null) {
            updateText.append("phone = ?, ");
            values.add(phone);
        }
        if (gstin != null && !gstin.trim().isEmpty()) {
            updateText.append("gstin = ?, ");
            values.add(gstin.trim());
        }
        if (values.isEmpty()) {
            throw new SQLException("Enter at least one customer field to update");
        }

        updateText.setLength(updateText.length() - 2);
        updateText.append(" where customer_id = ?");
        values.add(customerId);

        try (Connection con = homedb.getConnection();
             PreparedStatement update = con.prepareStatement(updateText.toString())) {
            for (int i = 0; i < values.size(); i++) {
                update.setObject(i + 1, values.get(i));
            }
            if (update.executeUpdate() == 0) {
                throw new SQLException("Customer ID was not found");
            }
        }
    }
}
