package item.Database;

import home.Database.homedb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class updateitemdb {

    public updateitemdb(Integer sno, String name, String description, Double amount) throws SQLException {

        ensureTable();
        if (sno == null) {
            throw new SQLException("S.No is required to update an item");
        }
        if (name != null && name.trim().isEmpty()) {
            throw new SQLException("Item name cannot be empty");
        }
        if (amount != null && amount < 0) {
            throw new SQLException("Item amount cannot be negative");
        }

        StringBuilder updateItem = new StringBuilder("update item set ");
        java.util.ArrayList<Object> values = new java.util.ArrayList<>();
        if (name != null) {
            updateItem.append("name = ?, ");
            values.add(name);
        }
        if (description != null) {
            updateItem.append("description = ?, ");
            values.add(description);
        }
        if (amount != null) {
            updateItem.append("amount = ?, ");
            values.add(amount);
        }
        if (values.isEmpty()) {
            throw new SQLException("Change at least one item detail before updating");
        }
        updateItem.setLength(updateItem.length() - 2);
        updateItem.append(" where sno = ?");
        values.add(sno);

        try (Connection con = homedb.getConnection();
             PreparedStatement update = con.prepareStatement(updateItem.toString())) {
            for (int i = 0; i < values.size(); i++) {
                update.setObject(i + 1, values.get(i));
            }
            if (update.executeUpdate() == 0) {
                throw new SQLException("Item number was not found");
            }
        }
    }

    private static void ensureTable() throws SQLException {

        String createTable = "begin execute immediate "
                + "'create table item (sno number, name varchar2(100), description varchar2(255), "
                + "amount number(12,2), constraint item_pk primary key (sno))'; "
                + "exception when others then if sqlcode != -955 then raise; end if; end;";

        try (Connection con = homedb.getConnection();
             Statement statement = con.createStatement()) {
            statement.execute(createTable);
            try {
                statement.execute("alter table item add constraint item_pk primary key (sno)");
            } catch (SQLException ex) {
                if (ex.getErrorCode() != 2260) {
                    throw ex;
                }
            }
        }
    }

}
