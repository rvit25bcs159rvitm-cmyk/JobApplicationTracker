public class Job {
    int id;
    String company;
    String role;
    String status;
    String date;

    public Job(int id, String company, String role, String status, String date) {
        this.id = id;
        this.company = company;
        this.role = role;
        this.status = status;
        this.date = date;
    }

    public void displayJob() {
        System.out.println("ID: " + id);
        System.out.println("Company: " + company);
        System.out.println("Role: " + role);
        System.out.println("Status: " + status);
        System.out.println("Date: " + date);
        System.out.println("-------------------------");
    }
} 
