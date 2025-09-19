package app.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class Database {
    private static HikariDataSource ds;
    private static final Properties APP_PROPS = new Properties();

    public static void init() {
        try (InputStream in = Database.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                APP_PROPS.load(in);
            }
        } catch (IOException e) { }

        String url = getenvOrProp("DB_URL", "jdbc:postgresql://localhost:5432/sparkdb");
        String user = getenvOrProp("DB_USER", "sparkuser");
        String pass = getenvOrProp("DB_PASSWORD", "sparkpass");

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setMaximumPoolSize(10);
        cfg.setMinimumIdle(1);
        cfg.setPoolName("spark-crud-pool");
        cfg.addDataSourceProperty("cachePrepStmts", "true");
        cfg.addDataSourceProperty("prepStmtCacheSize", "250");
        cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        ds = new HikariDataSource(cfg);

        String sql = "CREATE TABLE IF NOT EXISTS products (" +
                     "id SERIAL PRIMARY KEY, " +
                     "name TEXT NOT NULL, " +
                     "price NUMERIC(10,2) NOT NULL CHECK (price >= 0)" +
                     ");";
        try (Connection c = getConnection();
             var st = c.createStatement()) {
            st.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao criar tabela products", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (ds == null) throw new IllegalStateException("Database.init() não foi chamado");
        return ds.getConnection();
    }

    public static String getenvOrProp(String key, String def) {
        String v = System.getenv(key);
        if (v != null && !v.isBlank()) return v;
        v = System.getProperty(key);
        if (v != null && !v.isBlank()) return v;
        v = APP_PROPS.getProperty(key);
        return (v != null && !v.isBlank()) ? v : def;
    }

    public static String getProperty(String key) {
        return APP_PROPS.getProperty(key);
    }
}
