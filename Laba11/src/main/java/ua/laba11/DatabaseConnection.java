package ua.laba11;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Opens PostgreSQL connections using the local db.properties file. */
public final class DatabaseConnection {
    private DatabaseConnection() {}

    public static Connection open() throws IOException, SQLException {
        Path path = Path.of("db.properties");
        if (!Files.exists(path)) {
            throw new IOException("Missing db.properties. Copy db.properties.example to db.properties and set your PostgreSQL credentials.");
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        }
        String url = properties.getProperty("db.url", "jdbc:postgresql://localhost:5432/company_db");
        String user = properties.getProperty("db.user", "postgres");
        String password = properties.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }
}
