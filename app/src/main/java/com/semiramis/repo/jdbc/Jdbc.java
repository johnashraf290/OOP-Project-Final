package com.semiramis.repo.jdbc;

import com.semiramis.exception.DataAccessException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Small static helpers shared by every JDBC repository.
 * Each query gets its own connection, and the finally blocks make sure everything is closed,
 * even when an exception is thrown.
 */
final class Jdbc {
    private static final Object[] NO_PARAMS = new Object[0];

    private Jdbc() { }

    /** Runs a SELECT and returns every row as an array of column values (index 0 = first column). */
    static ArrayList<Object[]> rows(String sql, Object[] params) {
        Connection c = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            c = Database.getInstance().open();
            ps = c.prepareStatement(sql);
            bind(ps, params);
            rs = ps.executeQuery();
            int columns = rs.getMetaData().getColumnCount();
            ArrayList<Object[]> out = new ArrayList<>();
            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 0; i < columns; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                out.add(row);
            }
            return out;
        } catch (SQLException e) {
            throw new DataAccessException("Query failed: " + e.getMessage(), e);
        } finally {
            close(rs);
            close(ps);
            close(c);
        }
    }

    /** Overloaded: a SELECT without parameters. */
    static ArrayList<Object[]> rows(String sql) { return rows(sql, NO_PARAMS); }

    /** INSERT / UPDATE / DELETE inside a transaction the caller owns. Returns the number of changed rows. */
    static int update(Connection c, String sql, Object[] params) throws SQLException {
        PreparedStatement ps = null;
        try {
            ps = c.prepareStatement(sql);
            bind(ps, params);
            return ps.executeUpdate();
        } finally {
            close(ps);
        }
    }

    /** INSERT and return the generated IDENTITY value. */
    static int insert(Connection c, String sql, Object[] params) throws SQLException {
        PreparedStatement ps = null;
        ResultSet keys = null;
        try {
            ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, params);
            ps.executeUpdate();
            keys = ps.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        } finally {
            close(keys);
            close(ps);
        }
    }

    /** Opens a connection with auto-commit off, so several statements become one transaction. */
    static Connection begin() throws SQLException {
        Connection c = Database.getInstance().open();
        c.setAutoCommit(false);
        return c;
    }

    /** Undo the transaction after an error. Errors while undoing are ignored. */
    static void rollback(Connection c) {
        if (c == null) return;
        try {
            c.rollback();
        } catch (SQLException ignored) {
            // nothing more we can do
        }
    }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    // ---- closing (AutoCloseable is the interface Connection, Statement and ResultSet all implement)

    static void close(AutoCloseable resource) {
        if (resource == null) return;
        try {
            resource.close();
        } catch (Exception ignored) {
            // closing failed: nothing useful to do
        }
    }

    // ---- converting column values (they come back as Object, so we cast them)

    static int toInt(Object value) { return ((Number) value).intValue(); }

    /** For a column that may be NULL: returns null instead of failing. */
    static Integer toInteger(Object value) {
        if (value == null) return null;
        return Integer.valueOf(((Number) value).intValue());       // wrapper class
    }

    static String text(Object value) { return value == null ? null : value.toString().trim(); }

    static BigDecimal decimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        return new BigDecimal(value.toString());
    }

    static LocalDate date(Object value) {
        if (value instanceof Timestamp) return ((Timestamp) value).toLocalDateTime().toLocalDate();
        if (value instanceof java.sql.Date) return ((java.sql.Date) value).toLocalDate();
        throw new DataAccessException("Not a date: " + value);
    }
}
