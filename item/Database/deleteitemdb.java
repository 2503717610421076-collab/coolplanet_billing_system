package item.Database;

import home.Database.homedb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class deleteitemdb {

    public deleteitemdb(Integer sno) throws SQLException {

        ensureTable();

        try (Connection con = homedb.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (Statement lock = con.createStatement()) {
                    lock.execute("lock table item in exclusive mode");
                }

                int maxSno;
                try (Statement query = con.createStatement();
                     java.sql.ResultSet rs = query.executeQuery("select nvl(max(sno), 0) from item")) {
                    rs.next();
                    maxSno = rs.getInt(1);
                }

                try (PreparedStatement delete = con.prepareStatement("delete from item where sno = ?")) {
                    delete.setInt(1, sno);
                    if (delete.executeUpdate() == 0) {
                        throw new SQLException("Item number was not found");
                    }
                }

                int offset = maxSno + 1;
                try (PreparedStatement shift = con.prepareStatement("update item set sno = sno + ?")) {
                    shift.setInt(1, offset);
                    shift.executeUpdate();
                }

                java.util.ArrayList<Integer> serialNumbers = new java.util.ArrayList<>();
                try (Statement query = con.createStatement();
                     java.sql.ResultSet rs = query.executeQuery("select sno from item order by sno")) {
                    while (rs.next()) {
                        serialNumbers.add(rs.getInt(1));
                    }
                }

                try (PreparedStatement renumber = con.prepareStatement("update item set sno = ? where sno = ?")) {
                    for (int i = 0; i < serialNumbers.size(); i++) {
                        renumber.setInt(1, i + 1);
                        renumber.setInt(2, serialNumbers.get(i));
                        renumber.executeUpdate();
                    }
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
