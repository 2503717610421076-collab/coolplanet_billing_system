package item.Database;

import home.Database.homedb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import javax.swing.table.DefaultTableModel;

public class searchitemdb {

    public static Object[] getItemByName(String name) throws SQLException {

        ensureTable();

        String queryText = "select sno, name, description, amount from item "
                + "where lower(name) = ? order by sno";

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText)) {
            query.setString(1, name.trim().toLowerCase());

            try (ResultSet rs = query.executeQuery()) {
                if (rs.next()) {
                    return new Object[] {
                            rs.getInt("sno"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getDouble("amount")
                    };
                }
            }
        }

        return null;
    }

    public searchitemdb(DefaultTableModel model) throws SQLException {

        model.setRowCount(0);
        ensureTable();

        String queryText = "select sno, name, description, amount from item order by sno";

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText);
             ResultSet rs = query.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("sno"),
                        rs.getString("name"),
                        rs.getString("description"),
                        "",
                        rs.getObject("amount")
                });
            }
        }
    }

    public searchitemdb(DefaultTableModel model, Integer sno, String name, String description, Double amount)
            throws SQLException {

        model.setRowCount(0);
        ensureTable();

        StringBuilder queryText = new StringBuilder(
                "select sno, name, description, amount from item where 1=1");
        ArrayList<Object> parameters = new ArrayList<>();

        if (sno != null) {
            queryText.append(" and sno = ?");
            parameters.add(sno);
        }
        if (name != null && !name.trim().isEmpty()) {
            queryText.append(" and lower(name) like ?");
            parameters.add("%" + name.trim().toLowerCase() + "%");
        }
        if (description != null && !description.trim().isEmpty()) {
            queryText.append(" and lower(description) like ?");
            parameters.add("%" + description.trim().toLowerCase() + "%");
        }
        if (amount != null) {
            queryText.append(" and amount = ?");
            parameters.add(amount);
        }

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                query.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = query.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] {
                            rs.getInt("sno"),
                            rs.getString("name"),
                            rs.getString("description"),
                            "",
                            rs.getObject("amount")
                    });
                }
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
