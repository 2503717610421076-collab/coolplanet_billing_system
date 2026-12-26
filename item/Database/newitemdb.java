package item.Database;

import home.Database.homedb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class newitemdb {

    public static Integer getNextSno() throws SQLException {
        ensureTable();

        try (Connection con = homedb.getConnection();
             Statement statement = con.createStatement();
             ResultSet rs = statement.executeQuery("select nvl(max(sno), 0) + 1 from item")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public Integer addItem(String name, String description, Double amount) throws SQLException {

        ensureTable();

        try (Connection con = homedb.getConnection()) {
            con.setAutoCommit(false);
            try {
                Integer sno;
                try (Statement statement = con.createStatement()) {
                    statement.execute("lock table item in exclusive mode");
                    try (ResultSet rs = statement.executeQuery("select nvl(max(sno), 0) + 1 from item")) {
                        rs.next();
                        sno = rs.getInt(1);
                    }
                }

                String insertItem = "insert into item (sno, name, description, amount) values (?, ?, ?, ?)";
                try (PreparedStatement insert = con.prepareStatement(insertItem)) {
                    insert.setInt(1, sno);
                    insert.setString(2, name);
                    insert.setString(3, description);
                    insert.setDouble(4, amount);
                    insert.executeUpdate();
                }

                con.commit();
                return sno;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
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
