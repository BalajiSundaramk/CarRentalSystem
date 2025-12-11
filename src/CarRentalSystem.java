import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class CarRentalSystem {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in);
             Connection conn = Database.getConnection()) {

            System.out.println("Connected to Database Successfully!");

            mainLoop(conn, scanner);

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void mainLoop(Connection conn, Scanner scanner) {
        while (true) {
            System.out.println("\nCar Rental System");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Please enter a choice.");
                continue;
            }

            int choice;
            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number.");
                continue;
            }

            switch (choice) {
                case 1 -> Customer.register(conn, scanner);
                case 2 -> Customer.login(conn, scanner);
                case 3 -> Admin.menu(conn, scanner);
                case 4 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}
