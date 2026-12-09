package dev.galib.arenadesk.repository.jdbc;

import dev.galib.arenadesk.repository.DataAccessException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

/** Opens JDBC connections and creates the schema on first start. */
public final class Database {
    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        this.url = Objects.requireNonNull(url);
        this.user = user;
        this.password = password;
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Runs db/schema.sql. Every statement uses IF NOT EXISTS, so it is safe to run on each start. */
    public void migrate() {
        try (InputStream in = Database.class.getResourceAsStream("/db/schema.sql");
             Connection con = connect();
             Statement st = con.createStatement()) {
            String script = new String(Objects.requireNonNull(in, "schema.sql missing").readAllBytes(),
                    StandardCharsets.UTF_8);
            for (String sql : script.split(";")) {
                String trimmed = sql.replaceAll("(?m)^--.*$", "").trim();
                if (!trimmed.isEmpty()) {
                    st.execute(trimmed);
                }
            }
        } catch (IOException | SQLException ex) {
            throw new DataAccessException("Could not prepare the database at " + url, ex);
        }
    }
}
