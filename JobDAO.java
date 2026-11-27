import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.sql.ResultSet;
import java.sql.Statement;

public class JobDAO {

    public static void addJob(String company, String role,
            String status, String date, String deadline,
            String interview, String result) {

        String sql = "INSERT INTO applications "
                + "(company, role, status, date, deadline, interview, result) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, company);
            ps.setString(2, role);
            ps.setString(3, status);
            ps.setString(4, date);
            ps.setString(5, deadline);
            ps.setString(6, interview);
            ps.setString(7, result);

            ps.executeUpdate();

            System.out.println("Job application saved successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
public static void viewJobs() {

    String sql = "SELECT * FROM applications";

    try (Connection con = DatabaseConnection.getConnection();
         java.sql.Statement stmt = con.createStatement();
         java.sql.ResultSet rs = stmt.executeQuery(sql)) {

        System.out.println("\n--- Saved Job Applications ---");

        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("id"));
            System.out.println("Company: " + rs.getString("company"));
            System.out.println("Role: " + rs.getString("role"));
            System.out.println("Status: " + rs.getString("status"));
            System.out.println("----------------------");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}public static void updateStatus(int id, String newStatus) {

    String sql = "UPDATE applications SET status = ? WHERE id = ?";

    try (Connection con = DatabaseConnection.getConnection();
         java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, newStatus);
        ps.setInt(2, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Application status updated successfully!");
        } else {
            System.out.println("Application ID not found!");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}
public static void deleteJob(int id) {

    String sql = "DELETE FROM applications WHERE id = ?";

    try (Connection con = DatabaseConnection.getConnection();
         java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Application deleted successfully!");
        } else {
            System.out.println("Application ID not found!");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}
public static void searchJob(String company) {

    String sql = "SELECT * FROM applications WHERE company LIKE ?";

    try (Connection con = DatabaseConnection.getConnection();
         java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, "%" + company + "%");

        java.sql.ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {
            found = true;

            System.out.println("ID: " + rs.getInt("id"));
            System.out.println("Company: " + rs.getString("company"));
            System.out.println("Role: " + rs.getString("role"));
            System.out.println("Status: " + rs.getString("status"));
        }

        if (!found) {
            System.out.println("No application found!");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}
public static List<Map<String, Object>> getAllJobs() {

    List<Map<String, Object>> jobs = new ArrayList<>();

    String sql = "SELECT * FROM applications";

    try (Connection con = DatabaseConnection.getConnection();
         Statement stmt = con.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {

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

    } catch (Exception e) {
        e.printStackTrace();
    }

    return jobs;
}
public static void updateJob(int id, String company, String role,
        String status, String date) {

    String sql = "UPDATE applications SET company=?, role=?, status=?, date=? WHERE id=?";

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, company);
        ps.setString(2, role);
        ps.setString(3, status);
        ps.setString(4, date);
        ps.setInt(5, id);

        ps.executeUpdate();

        System.out.println("Application updated successfully!");

    } catch (Exception e) {
        e.printStackTrace();
    }
}
}