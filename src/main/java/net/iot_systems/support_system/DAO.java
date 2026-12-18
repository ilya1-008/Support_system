package net.iot_systems.support_system;

import org.sqlite.JDBC;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DAO {

    private Connection conn;

    public DAO() {
    }

    public void open(String url) throws SQLException {
        DriverManager.registerDriver(new JDBC());
        conn = DriverManager.getConnection(url);
        createTable();
    }

    public void updateURL(String url) throws SQLException {
        close();
        open(url);
    }

    public boolean isOpen() {
        return conn != null;
    }

    public void close() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
        conn = null;
    }

    private Connection requireConn() {
        if (conn == null) {
            throw new IllegalStateException("DAO не открыт");
        }
        return conn;
    }

    private void createTable() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS tickets (
                id            INTEGER PRIMARY KEY,
                priority      INTEGER NOT NULL,
                status        INTEGER NOT NULL,
                user          TEXT    NOT NULL,
                text          TEXT,
                creation_date INTEGER NOT NULL
            )
            """;
        try (Statement st = requireConn().createStatement()) {
            st.execute(sql);
        }
    }

    public void insert(Ticket t) throws SQLException {
        String sql = """
            INSERT INTO tickets (id, priority, status, user, text, creation_date)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = requireConn().prepareStatement(sql)) {
            ps.setInt   (1, t.GetId());
            ps.setInt   (2, t.GetPriority());
            ps.setInt   (3, t.GetStatus() ? 1 : 0);
            ps.setString(4, t.GetUser());
            ps.setString(5, encodeText(t.GetText()));
            ps.setLong  (6, t.GetCreationDate().getTime());
            ps.executeUpdate();
        }
    }

    public Ticket findById(int id) throws SQLException {
        String sql = """
            SELECT id, priority, status, user, text, creation_date
            FROM tickets WHERE id = ?
            """;
        try (PreparedStatement ps = requireConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Ticket> findAll() throws SQLException {
        List<Ticket> result = new ArrayList<>();
        String sql = """
            SELECT id, priority, status, user, text, creation_date
            FROM tickets ORDER BY id
            """;
        try (Statement st = requireConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public boolean update(Ticket t) throws SQLException {
        String sql = """
            UPDATE tickets
               SET priority = ?, status = ?, user = ?, text = ?, creation_date = ?
             WHERE id = ?
            """;
        try (PreparedStatement ps = requireConn().prepareStatement(sql)) {
            ps.setInt   (1, t.GetPriority());
            ps.setInt   (2, t.GetStatus() ? 1 : 0);
            ps.setString(3, t.GetUser());
            ps.setString(4, encodeText(t.GetText()));
            ps.setLong  (5, t.GetCreationDate().getTime());
            ps.setInt   (6, t.GetId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM tickets WHERE id = ?";
        try (PreparedStatement ps = requireConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM tickets";
        try (Statement st = requireConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    private Ticket mapRow(ResultSet rs) throws SQLException {
        return new Ticket(
                rs.getInt("id"),
                rs.getInt("priority"),
                rs.getInt("status") != 0,
                rs.getString("user"),
                decodeText(rs.getString("text")),
                new Date(rs.getLong("creation_date"))
        );
    }

    private static String encodeText(String[] text) {
        if (text == null) return null;
        StringBuilder sb = new StringBuilder();
        for (String s : text) {
            if (s == null) s = "";
            sb.append(s.length()).append(':').append(s);
        }
        return sb.toString();
    }

    private static String[] decodeText(String encoded) {
        if (encoded == null) return null;
        List<String> list = new ArrayList<>();
        int i = 0;
        while (i < encoded.length()) {
            int colon = encoded.indexOf(':', i);
            if (colon < 0) {
                list.add(encoded.substring(i));
                break;
            }
            int len;
            try {
                len = Integer.parseInt(encoded.substring(i, colon));
            } catch (NumberFormatException ex) {
                list.add(encoded.substring(i));
                break;
            }
            int start = colon + 1;
            int end   = Math.min(start + len, encoded.length());
            list.add(encoded.substring(start, end));
            i = end;
        }
        return list.toArray(new String[0]);
    }
}