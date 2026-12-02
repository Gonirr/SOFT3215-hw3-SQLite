package storage;

import java.sql.*;

public final class Database {
    public static Connection open(String file) {
        try {
            Connection c = DriverManager.getConnection("jdbc:sqlite:" + file);
            try (Statement s = c.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
                s.execute("CREATE TABLE IF NOT EXISTS books(isbn TEXT PRIMARY KEY, "
                        + "title TEXT NOT NULL, author TEXT NOT NULL)");
                s.execute("CREATE TABLE IF NOT EXISTS members(id TEXT PRIMARY KEY, "
                        + "name TEXT NOT NULL)");
                s.execute("CREATE TABLE IF NOT EXISTS loans("
                        + "isbn TEXT PRIMARY KEY REFERENCES books(isbn), "
                        + "member_id TEXT NOT NULL REFERENCES members(id))");
            }
            return c;
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot open database", e);
        }
    }
}