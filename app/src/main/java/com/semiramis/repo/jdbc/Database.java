package com.semiramis.repo.jdbc;

import com.semiramis.exception.DataAccessException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton that knows how to open connections to SQL Server.
 * Settings come from system properties or environment variables, with local-dev defaults:
 *   semiramis.db.url / SEMIRAMIS_DB_URL, semiramis.db.user / SEMIRAMIS_DB_USER, semiramis.db.password / SEMIRAMIS_DB_PASSWORD
 */
public final class Database {
    private static final Database INSTANCE = new Database();

    private final String url;
    private final String user;
    private final String password;

    private Database() {
        url = setting("semiramis.db.url", "SEMIRAMIS_DB_URL",
                "jdbc:sqlserver://localhost:1433;databaseName=Semiramis1;encrypt=true;trustServerCertificate=true");
        user = setting("semiramis.db.user", "SEMIRAMIS_DB_USER", "semiramis_app");      // local login made for this app
        password = setting("semiramis.db.password", "SEMIRAMIS_DB_PASSWORD", "SemiramisApp2026");
    }

    public static Database getInstance() { return INSTANCE; }

    public Connection open() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("Cannot connect to SQL Server (" + e.getMessage() + ")", e);
        }
    }

    private static String setting(String prop, String env, String fallback) {
        String v = System.getProperty(prop);
        if (v == null || v.isBlank()) v = System.getenv(env);
        return (v == null || v.isBlank()) ? fallback : v;
    }
}
