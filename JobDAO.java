import java.sql.*;
import java.util.*;

public class JobDAO {

    public static int registerUser(String name, String email,
                                   String passwordHash) throws SQLException {

        String sql = "INSERT INTO users (name, email, password_hash) "
                   + "VALUES (?, ?, ?) RETURNING id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, passwordHash);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) return rs.getInt("id");
        }

        throw new SQLException("User registration failed");
    }

    public static Map<String, Object> findUser(String email)
            throws SQLException {

        String sql = "SELECT id, name, email, password_hash "
                   + "FROM users WHERE email = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Map<String, Object> user = new HashMap<>();
                user.put("id", rs.getInt("id"));
                user.put("name", rs.getString("name"));
                user.put("email", rs.getString("email"));
                user.put("password_hash", rs.getString("password_hash"));
                return user;
            }
        }

        return null;
    }

    public static void addJob(int userId, String company,
            String role, String status, String date,
            String deadline, String interview, String result)
            throws SQLException {

        String sql = "INSERT INTO applications "
                + "(user_id, company, role, status, date, deadline, interview, result) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, company);
            ps.setString(3, role);
            ps.setString(4, status);
            ps.setString(5, date);
            ps.setString(6, deadline);
            ps.setString(7, interview);
            ps.setString(8, result);

            ps.executeUpdate();
        }
    }

    public static List<Map<String, Object>> getAllJobs(int userId)
            throws SQLException {

        List<Map<String, Object>> jobs = new ArrayList<>();

        String sql = "SELECT * FROM applications WHERE user_id = ? "
                   + "ORDER BY id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> job = new LinkedHashMap<>();

                job.put("id", rs.getInt("id"));
                job.put("company", rs.getString("company"));
                job.put("role", rs.getString("role"));
                job.put("status", rs.getString("status"));
                job.put("date", rs.getString("date"));
                job.put("deadline", rs.getString("deadline"));
                job.put("interview", rs.getString("interview"));
                job.put("result", rs.getString("result"));

                jobs.add(job);
            }
        }

        return jobs;
    }

    public static void deleteJob(int id, int userId)
            throws SQLException {

        String sql = "DELETE FROM applications WHERE id = ? AND user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public static void updateJob(int id, int userId,
            String company, String role, String status, String date)
            throws SQLException {

        String sql = "UPDATE applications "
                + "SET company=?, role=?, status=?, date=? "
                + "WHERE id=? AND user_id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, company);
            ps.setString(2, role);
            ps.setString(3, status);
            ps.setString(4, date);
            ps.setInt(5, id);
            ps.setInt(6, userId);

            ps.executeUpdate();
        }
    }
    public static void createSession(String token, int userId)
            throws SQLException {

        String sql = "INSERT INTO sessions (token, user_id) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, token);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public static Integer getSessionUserId(String token)
            throws SQLException {

        String sql = "SELECT user_id FROM sessions WHERE token = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, token);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }
        }

        return null;
    }
}
