package bill.Database;

import home.Database.homedb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.table.DefaultTableModel;

public class updatebilldb {

    public updatebilldb(Long billNo, String name, String address, Long phone, String gstin,
            String hsn, Double total, Double cgst, Double sgst, Double grandTotal,
            DefaultTableModel model) throws SQLException {

        newbilldb.ensureTable();

        try (Connection con = homedb.getConnection()) {
            con.setAutoCommit(false);

            try {
                Long billId = null;
                try (PreparedStatement findBill = con.prepareStatement(
                        "select bill_id from bill where bill_no = ?")) {
                    findBill.setLong(1, billNo);
                    try (ResultSet rs = findBill.executeQuery()) {
                        if (rs.next()) {
                            billId = rs.getLong(1);
                        }
                    }
                }

                if (billId == null) {
                    throw new SQLException("Bill number was not found");
                }

                String updateBill = "update bill set customer_name = ?, customer_address = ?, phone = ?, "
                        + "gstin = ?, hsn_code = ?, total_amount = ?, cgst = ?, sgst = ?, grand_total = ?, "
                        + "bill_name = ?, bill_date = sysdate "
                        + "where bill_no = ?";
                try (PreparedStatement update = con.prepareStatement(updateBill)) {
                    update.setString(1, name);
                    update.setString(2, address);
                    update.setObject(3, phone);
                    update.setString(4, gstin);
                    update.setString(5, hsn);
                    update.setDouble(6, total);
                    update.setDouble(7, cgst);
                    update.setDouble(8, sgst);
                    update.setDouble(9, grandTotal);
                    update.setString(10, name.trim() + "_" + LocalDate.now() + "_" + billNo);
                    update.setLong(11, billNo);
                    update.executeUpdate();
                }

                try (PreparedStatement deleteItems = con.prepareStatement(
                        "delete from bill_item where bill_id = ?")) {
                    deleteItems.setLong(1, billId);
                    deleteItems.executeUpdate();
                }

                String insertItem = "insert into bill_item "
                        + "(bill_id, sno, item_name, description, quantity, amount, item_total) "
                        + "values (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement insert = con.prepareStatement(insertItem)) {
                    for (int i = 0; i < model.getRowCount(); i++) {
                        int serialNumber = Integer.parseInt(String.valueOf(model.getValueAt(i, 0)));
                        double quantity = Double.parseDouble(String.valueOf(model.getValueAt(i, 3)));
                        double amount = Double.parseDouble(String.valueOf(model.getValueAt(i, 4)));
                        insert.setLong(1, billId);
                        insert.setInt(2, serialNumber);
                        insert.setString(3, String.valueOf(model.getValueAt(i, 1)));
                        insert.setString(4, String.valueOf(model.getValueAt(i, 2)));
                        insert.setDouble(5, quantity);
                        insert.setDouble(6, amount);
                        insert.setDouble(7, quantity * amount);
                        insert.executeUpdate();
                    }
                }

                con.commit();
            } catch (SQLException | NumberFormatException ex) {
                con.rollback();
                if (ex instanceof SQLException) {
                    throw (SQLException) ex;
                }
                throw new SQLException("Invalid bill item quantity or amount", ex);
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
