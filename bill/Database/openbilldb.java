package bill.Database;

import home.Database.homedb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.swing.table.DefaultTableModel;

public class openbilldb {

    public openbilldb(DefaultTableModel model) throws SQLException {
        searchBills(model, null, null);
    }

    public openbilldb(DefaultTableModel model, String name, Long billNo) throws SQLException {
        searchBills(model, name, billNo);
    }

    public static void searchBills(DefaultTableModel model, String name, Long billNo) throws SQLException {

        model.setRowCount(0);
        newbilldb.ensureTable();

        StringBuilder queryText = new StringBuilder(
                "select sno, bill_no, bill_name, customer_name, bill_date, grand_total from bill where 1=1");
        ArrayList<Object> parameters = new ArrayList<>();

        if (name != null && !name.trim().isEmpty()) {
            queryText.append(" and lower(customer_name) like ?");
            parameters.add("%" + name.trim().toLowerCase() + "%");
        }
        if (billNo != null) {
            queryText.append(" and bill_no = ?");
            parameters.add(billNo);
        }
        queryText.append(" order by bill_no desc");

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                query.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = query.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] {
                            rs.getObject("sno"),
                            rs.getObject("bill_no"),
                            rs.getString("bill_name"),
                            rs.getString("customer_name"),
                            rs.getDate("bill_date"),
                            rs.getObject("grand_total")
                    });
                }
            }
        }
    }

    public static void getBillDetails(Long billNo, DefaultTableModel model) throws SQLException {

        model.setRowCount(0);
        newbilldb.ensureTable();

        String queryText = "select bi.sno, bi.item_name, bi.description, bi.quantity, bi.amount, bi.item_total "
                + "from bill b join bill_item bi on b.bill_id = bi.bill_id "
                + "where b.bill_no = ? order by bi.sno";

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText)) {
            query.setLong(1, billNo);

            try (ResultSet rs = query.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] {
                            rs.getObject("sno"),
                            rs.getString("item_name"),
                            rs.getString("description"),
                            rs.getObject("quantity"),
                            rs.getObject("amount"),
                            rs.getObject("item_total")
                    });
                }
            }
        }
    }

    public static Object[] getBillHeader(Long billNo) throws SQLException {

        newbilldb.ensureTable();
        String queryText = "select customer_name, customer_address, phone, gstin, hsn_code, "
                + "total_amount, cgst, sgst, grand_total, bill_name, bill_date from bill where bill_no = ?";

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText)) {
            query.setLong(1, billNo);

            try (ResultSet rs = query.executeQuery()) {
                if (rs.next()) {
                    return new Object[] {
                            rs.getString("customer_name"),
                            rs.getString("customer_address"),
                            rs.getObject("phone"),
                            rs.getString("gstin"),
                            rs.getString("hsn_code"),
                            rs.getObject("total_amount"),
                            rs.getObject("cgst"),
                            rs.getObject("sgst"),
                            rs.getObject("grand_total"),
                            rs.getString("bill_name"),
                            rs.getDate("bill_date")
                    };
                }
            }
        }

        return null;
    }
}
