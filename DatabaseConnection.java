import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:database/jobtracker.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void main(String[] args) {

        String sql = "CREATE TABLE IF NOT EXISTS applications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "company TEXT NOT NULL, " +
                "role TEXT NOT NULL, " +
                "status TEXT, " +
                "date TEXT, " +
                "deadline TEXT, " +
                "interview TEXT, " +
                "result TEXT)";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);

            System.out.println("Database connected successfully!");
            System.out.println("Applications table created successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}