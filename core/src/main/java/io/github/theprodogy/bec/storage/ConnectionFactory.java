package io.github.theprodogy.bec.storage;

import io.github.theprodogy.bec.config.MysqlSettings;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

@FunctionalInterface
public interface ConnectionFactory {

    Connection open() throws SQLException;

    static ConnectionFactory sqlite(File file) {
        return () -> {
            load("org.sqlite.JDBC");
            Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA journal_mode=WAL");
                statement.execute("PRAGMA synchronous=NORMAL");
                statement.execute("PRAGMA busy_timeout=5000");
            }
            return connection;
        };
    }

    static ConnectionFactory mysql(MysqlSettings settings) {
        return () -> {
            load("com.mysql.cj.jdbc.Driver");
            Properties properties = new Properties();
            properties.setProperty("user", settings.username());
            properties.setProperty("password", settings.password());
            properties.setProperty("useSSL", String.valueOf(settings.useSsl()));
            properties.setProperty("allowPublicKeyRetrieval", String.valueOf(!settings.useSsl()));
            properties.setProperty("characterEncoding", "utf8");
            properties.setProperty("connectTimeout", "5000");
            properties.setProperty("socketTimeout", "30000");
            String url = "jdbc:mysql://" + settings.host() + ":" + settings.port() + "/" + settings.database();
            return DriverManager.getConnection(url, properties);
        };
    }

    private static void load(String driver) throws SQLException {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC driver " + driver + " is not available on this server", e);
        }
    }
}
