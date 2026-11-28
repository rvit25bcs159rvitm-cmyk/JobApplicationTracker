import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {

        try {
            String databaseUrl = System.getenv("DATABASE_URL");

            if (databaseUrl == null || databaseUrl.isEmpty()) {
                throw new SQLException("DATABASE_URL is missing!");
            }

            URI uri = URI.create(databaseUrl);

            String[] credentials = uri.getRawUserInfo().split(":", 2);

            String username = URLDecoder.decode(
                credentials[0], StandardCharsets.UTF_8
            );

            String password = URLDecoder.decode(
                credentials[1], StandardCharsets.UTF_8
            );

            int port = uri.getPort() == -1 ? 5432 : uri.getPort();

            String jdbcUrl = "jdbc:postgresql://"
                    + uri.getHost()
                    + ":" + port
                    + uri.getPath()
                    + "?sslmode=require";

            Properties properties = new Properties();
            properties.setProperty("user", username);
            properties.setProperty("password", password);

            return DriverManager.getConnection(jdbcUrl, properties);

        } catch (Exception e) {
            throw new SQLException("Database connection failed!", e);
        }
    }
}
