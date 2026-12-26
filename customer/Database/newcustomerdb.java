package customer.Database;

import home.Database.homedb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class newcustomerdb {

    private static boolean schemaChecked;
    private static boolean uniqueKeyReady;

    public newcustomerdb(String name, String address, Long phone, String gstin) throws SQLException {
        ensureTable();
        if (name == null || name.trim().isEmpty() || phone == null) {
            throw new SQLException("Customer name and phone number are required");
        }
        checkCustomerKey(name, phone);

        String insertCustomer = "insert into customer (name, address, phone, gstin) values (?, ?, ?, ?)";

        try (Connection con = homedb.getConnection();
             PreparedStatement insert = con.prepareStatement(insertCustomer)) {
            insert.setString(1, name);
            insert.setString(2, address);
            insert.setObject(3, phone);
            insert.setString(4, gstin);
            insert.executeUpdate();
        }
    }

    public static ArrayList<Object[]> findByName(String name) throws SQLException {
        ensureTable();

        ArrayList<Object[]> customers = new ArrayList<>();
        String queryText = "select name, address, phone, gstin, customer_id from customer "
                + "where lower(name) = ? order by phone";

        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText)) {
            query.setString(1, name.trim().toLowerCase());

            try (ResultSet rs = query.executeQuery()) {
                while (rs.next()) {
                    customers.add(new Object[] {
                            rs.getString("name"),
                            rs.getString("address"),
                            rs.getObject("phone"),
                            rs.getString("gstin"),
                            rs.getObject("customer_id")
                    });
                }
            }
        }

        return customers;
    }

    public static synchronized void ensureTable() throws SQLException {
        if (schemaChecked) {
            return;
        }

        String createTable = "begin execute immediate "
                + "'create table customer (customer_id number, name varchar2(100), address varchar2(255), "
                + "phone number(15), gstin varchar2(20), constraint customer_pk primary key (name, phone), "
                + "constraint customer_uid_uk unique (customer_id))'; "
                + "exception when others then if sqlcode != -955 then raise; end if; end;";

        try (Connection con = homedb.getConnection();
             Statement statement = con.createStatement()) {
            statement.execute(createTable);
            addColumn(statement, "customer_id number");
            statement.execute(createSequence);
            statement.executeUpdate("update customer set customer_id = customer_id_seq.nextval "
                    + "where customer_id is null");

            try {
                statement.execute("alter table customer modify (customer_id not null)");
            } catch (SQLException ex) {
                if (ex.getErrorCode() != 1442) {
                    throw ex;
                }
            }

            statement.executeUpdate("delete from customer c where rowid > "
                    + "(select min(d.rowid) from customer d where d.name = c.name and d.phone = c.phone "
                    + "and decode(d.address, c.address, 1, 0) = 1 "
                    + "and decode(d.gstin, c.gstin, 1, 0) = 1)");

            if (!hasCompositePrimaryKey(con)) {
                try {
                    statement.execute("alter table customer add constraint customer_pk "
                            + "primary key (name, phone)");
                } catch (SQLException ex) {
                    if (ex.getErrorCode() != 2260 && ex.getErrorCode() != 2437) {
                        throw ex;
                    }
                }
            }

            try {
                statement.execute("alter table customer add constraint customer_uid_uk unique (customer_id)");
            } catch (SQLException ex) {
                if (ex.getErrorCode() != 2261 && ex.getErrorCode() != 2264) {
                    throw ex;
                }
            }

            statement.execute(createIdTrigger);
            uniqueKeyReady = hasCompositePrimaryKey(con);
            schemaChecked = true;
        }
    }

    private static void addColumn(Statement statement, String column) throws SQLException {
        try {
            statement.execute("alter table customer add (" + column + ")");
        } catch (SQLException ex) {
            if (ex.getErrorCode() != 1430) {
                throw ex;
            }
        }
    }

    private static boolean hasCompositePrimaryKey(Connection con) throws SQLException {
        String queryText = "select count(*) from user_constraints c where c.table_name = 'CUSTOMER' "
                + "and c.constraint_type = 'P' and "
                + "(select count(*) from user_cons_columns x where x.constraint_name = c.constraint_name "
                + "and x.table_name = c.table_name) = 2 and "
                + "(select count(*) from user_cons_columns x where x.constraint_name = c.constraint_name "
                + "and x.table_name = c.table_name and x.column_name in ('NAME', 'PHONE')) = 2";
        try (Statement statement = con.createStatement();
             ResultSet rs = statement.executeQuery(queryText)) {
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public static boolean isPrimaryKeyReady() throws SQLException {
        ensureTable();
        return uniqueKeyReady;
    }

    public static void checkCustomerKey(String name, Long phone) throws SQLException {
        checkCustomerKey(name, phone, null);
    }

    public static void checkCustomerKey(String name, Long phone, Long exceptCustomerId) throws SQLException {
        ensureTable();
        if (name == null || name.trim().isEmpty() || phone == null) {
            throw new SQLException("Customer name and phone number are required");
        }

        String queryText = "select count(*) from customer where lower(name) = ? and phone = ?"
                + (exceptCustomerId == null ? "" : " and customer_id <> ?");
        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText)) {
            query.setString(1, name.trim().toLowerCase());
            query.setLong(2, phone);
            if (exceptCustomerId != null) {
                query.setLong(3, exceptCustomerId);
            }
            try (ResultSet rs = query.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new SQLException("A customer with this name and phone number already exists");
                }
            }
        }
    }

    public static int countCustomerKey(String name, Long phone) throws SQLException {
        ensureTable();
        if (name == null || phone == null) {
            return 0;
        }

        String queryText = "select count(*) from customer where lower(name) = ? and phone = ?";
        try (Connection con = homedb.getConnection();
             PreparedStatement query = con.prepareStatement(queryText)) {
            query.setString(1, name.trim().toLowerCase());
            query.setLong(2, phone);
            try (ResultSet rs = query.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static final String createSequence = "declare next_id number; begin "
            + "select count(*) into next_id from user_sequences where sequence_name = 'CUSTOMER_ID_SEQ'; "
            + "if next_id = 0 then select nvl(max(customer_id), 0) + 1 into next_id from customer; "
            + "execute immediate 'create sequence customer_id_seq start with ' || next_id || ' increment by 1'; "
            + "end if; end;";

    private static final String createIdTrigger = "declare trigger_count number; begin "
            + "select count(*) into trigger_count from user_triggers where trigger_name = 'CUSTOMER_ID_BI'; "
            + "if trigger_count = 0 then execute immediate "
            + "'create or replace trigger customer_id_bi before insert on customer for each row "
            + "when (new.customer_id is null) begin select customer_id_seq.nextval into :new.customer_id "
            + "from dual; end;'; end if; end;";
}
