package bill.Database;

import home.Database.homedb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class deletebilldb {

    public deletebilldb(Long billNo) throws SQLException {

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

                try (PreparedStatement deleteItems = con.prepareStatement(
                        "delete from bill_item where bill_id = ?")) {
                    deleteItems.setLong(1, billId);
                    deleteItems.executeUpdate();
                }

                try (PreparedStatement deleteBill = con.prepareStatement(
                        "delete from bill where bill_no = ?")) {
                    deleteBill.setLong(1, billNo);
                    deleteBill.executeUpdate();
                }

                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
