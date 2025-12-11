import java.sql.*;
import java.util.Scanner;

public class Rental {

    public static void customerMenu(Connection conn, Scanner scanner, int customerId) {
        while (true) {
            System.out.println("\nCustomer Menu");
            System.out.println("1. View Available Cars");
            System.out.println("2. Rent a Car");
            System.out.println("3. Return a Car");
            System.out.println("4. Logout");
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
                case 1 -> Car.viewAvailableCars(conn);
                case 2 -> rentCar(conn, scanner, customerId);
                case 3 -> returnCar(conn, scanner, customerId);
                case 4 -> {
                    System.out.println("Logged Out!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    public static void rentCar(Connection conn, Scanner scanner, int customerId) {
        System.out.print("Enter Car ID to Rent: ");
        String line = scanner.nextLine().trim();
        int carId;
        try {
            carId = Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Car ID.");
            return;
        }

        String checkAvail = "SELECT availability FROM Cars WHERE car_id = ?";
        String insertRental = "INSERT INTO Rentals (customer_id, car_id, rental_date) VALUES (?, ?, CURDATE())";
        String updateCar = "UPDATE Cars SET availability = 0 WHERE car_id = ?";

        try {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement psCheck = conn.prepareStatement(checkAvail)) {
                psCheck.setInt(1, carId);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Car not found with id: " + carId);
                        conn.rollback();
                        return;
                    }
                    int v = rs.getInt("availability"); // 1 = available, 0 = not
                    if (v != 1) {
                        System.out.println("Car is not available to rent.");
                        conn.rollback();
                        return;
                    }
                }
            }

            try (PreparedStatement psInsert = conn.prepareStatement(insertRental)) {
                psInsert.setInt(1, customerId);
                psInsert.setInt(2, carId);
                int r = psInsert.executeUpdate();
                if (r == 0) {
                    System.out.println("Failed to create rental record.");
                    conn.rollback();
                    return;
                }
            }

            try (PreparedStatement psUpdate = conn.prepareStatement(updateCar)) {
                psUpdate.setInt(1, carId);
                int u = psUpdate.executeUpdate();
                if (u == 0) {
                    System.out.println("Failed to update car availability.");
                    conn.rollback();
                    return;
                }
            }

            conn.commit();
            System.out.println("Car Rented Successfully!");
            conn.setAutoCommit(origAuto);
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignore) {}
            System.out.println("Error while renting car: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignore) {}
        }
    }

    public static void returnCar(Connection conn, Scanner scanner, int customerId) {
        System.out.print("Enter Car ID to Return: ");
        String line = scanner.nextLine().trim();
        int carId;
        try {
            carId = Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Car ID.");
            return;
        }

        String checkRental = "SELECT rental_id FROM Rentals WHERE customer_id = ? AND car_id = ? AND return_date IS NULL";
        String updateRental = "UPDATE Rentals SET return_date = CURDATE() WHERE rental_id = ?";
        String updateCar = "UPDATE Cars SET availability = 1 WHERE car_id = ?";

        try {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int rentalId = -1;
            try (PreparedStatement psCheck = conn.prepareStatement(checkRental)) {
                psCheck.setInt(1, customerId);
                psCheck.setInt(2, carId);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("No active rental found for this customer and car (maybe already returned).");
                        conn.rollback();
                        return;
                    }
                    rentalId = rs.getInt("rental_id");
                }
            }

            try (PreparedStatement psUpdateRental = conn.prepareStatement(updateRental)) {
                psUpdateRental.setInt(1, rentalId);
                int ur = psUpdateRental.executeUpdate();
                if (ur == 0) {
                    System.out.println("Failed to update rental (return_date).");
                    conn.rollback();
                    return;
                }
            }

            try (PreparedStatement psUpdateCar = conn.prepareStatement(updateCar)) {
                psUpdateCar.setInt(1, carId);
                int uc = psUpdateCar.executeUpdate();
                if (uc == 0) {
                    System.out.println("Failed to update car availability.");
                    conn.rollback();
                    return;
                }
            }

            conn.commit();
            System.out.println("Car Returned Successfully! Now available for rental.");
            conn.setAutoCommit(origAuto);
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignore) {}
            System.out.println("Error while returning car: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignore) {}
        }
    }
}
