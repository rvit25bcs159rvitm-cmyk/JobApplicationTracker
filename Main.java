import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static ArrayList<Job> jobs = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== JOB APPLICATION TRACKER =====");
            System.out.println("1. Add Job Application");
            System.out.println("2. View All Applications");
            System.out.println("3. Update Application Status");
System.out.println("4. Delete Application");
System.out.println("5. Search Application");
System.out.println("6. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    addJob();
                    break;

                case 2:
                    viewJobs();
                    break;

                case 3:
    updateJob();
    break;

case 4:
    deleteJob();
    break;
case 5:
    searchJob();
    break;

case 6:
    System.out.println("Thank you for using Job Tracker!");
    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }

    static void addJob() {

        System.out.print("Enter Company Name: ");
        String company = sc.nextLine();

        System.out.print("Enter Job Role: ");
        String role = sc.nextLine();

        System.out.print("Enter Application Status: ");
        String status = sc.nextLine();

        System.out.print("Enter Application Date: ");
        String date = sc.nextLine();

        int id = jobs.size() + 1;

        Job j = new Job(id, company, role, status, date);

        jobs.add(j);

        System.out.println("Job Application Added Successfully!");
    }

    static void viewJobs() {

        if (jobs.isEmpty()) {
            System.out.println("No applications found!");
        } else {

            for (Job j : jobs) {
                j.displayJob();
            }
        }
    }
static void updateJob() {

    System.out.print("Enter Job ID: ");
    int id = sc.nextInt();
    sc.nextLine();

    boolean found = false;

    for (Job j : jobs) {

        if (j.id == id) {

            System.out.print("Enter New Status: ");
            j.status = sc.nextLine();

            System.out.println("Status Updated Successfully!");
            found = true;
            break;
        }
    }

    if (!found) {
        System.out.println("Job ID Not Found!");
    }
}static void deleteJob() {

    System.out.print("Enter Job ID to delete: ");
    int id = sc.nextInt();

    boolean found = false;

    for (Job j : jobs) {

        if (j.id == id) {
            jobs.remove(j);
            System.out.println("Application Deleted Successfully!");
            found = true;
            break;
        }
    }

    if (!found) {
        System.out.println("Job ID Not Found!");
    }
}static void searchJob() {

    sc.nextLine();

    System.out.print("Enter Company Name to Search: ");
    String name = sc.nextLine();

    boolean found = false;

    for (Job j : jobs) {

        if (j.company.equalsIgnoreCase(name)) {

            j.displayJob();
            found = true;
        }
    }

    if (!found) {
        System.out.println("No Application Found!");
    }
}}