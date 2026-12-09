package dev.galib.arenadesk.repository.jdbc;

import dev.galib.arenadesk.repository.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Tiny JDBC helper: prepared statements only, resources always closed. */
final class Jdbc {
    private final Database db;

    Jdbc(Database db) {
        this.db = db;
    }

    @FunctionalInterface
    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection con = db.connect(); PreparedStatement ps = prepare(con, sql, false, params);
             ResultSet rs = ps.executeQuery()) {
            List<T> out = new ArrayList<>();
            while (rs.next()) {
                out.add(mapper.map(rs));
            }
            return out;
        } catch (SQLException ex) {
            throw new DataAccessException("Query failed: " + ex.getMessage(), ex);
        }
    }

    <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = query(sql, mapper, params);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    boolean exists(String sql, Object... params) {
        return !query(sql, rs -> Boolean.TRUE, params).isEmpty();
    }

    /** Runs an INSERT and returns the generated key. */
    long insert(String sql, Object... params) {
        try (Connection con = db.connect(); PreparedStatement ps = prepare(con, sql, true, params)) {
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Insert failed: " + ex.getMessage(), ex);
        }
    }

    void update(String sql, Object... params) {
        try (Connection con = db.connect(); PreparedStatement ps = prepare(con, sql, false, params)) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Update failed: " + ex.getMessage(), ex);
        }
    }

    private static PreparedStatement prepare(Connection con, String sql, boolean keys, Object... params)
            throws SQLException {
        PreparedStatement ps = keys
                ? con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
                : con.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, toSql(params[i]));
        }
        return ps;
    }

    private static Object toSql(Object value) {
        if (value instanceof java.time.LocalDate d) {
            return java.sql.Date.valueOf(d);
        }
        if (value instanceof java.time.LocalTime t) {
            return java.sql.Time.valueOf(t);
        }
        if (value instanceof java.time.LocalDateTime dt) {
            return java.sql.Timestamp.valueOf(dt);
        }
        if (value instanceof Enum<?> e) {
            return e.name();
        }
        return value;
    }
}
