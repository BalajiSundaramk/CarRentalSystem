import java.sql.Connection;
import java.util.Scanner;

public class Admin {

    public static void menu(Connection conn, Scanner scanner) {
        while (true) {
            System.out.println("\nAdmin Menu");
            System.out.println("1. Add Car");
            System.out.println("2. View Available Cars");
            System.out.println("3. Logout");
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
                System.out.println("Please enter a valid number (1-3).");
                continue;
            }

            switch (choice) {
                case 1 -> Car.addCar(conn, scanner);
                case 2 -> Car.viewAvailableCars(conn);
                case 3 -> {
                    System.out.println("Logged Out!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}
