import java.sql.*;
import java.util.Scanner;

public class Car {
    public static void viewAvailableCars(Connection conn) {
        String query = "SELECT car_id, brand, model, year, price_per_day, availability FROM Cars ORDER BY car_id";
        try (PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nAvailable Cars:");
            boolean found = false;
            while (rs.next()) {
                int carId = rs.getInt("car_id");
                String brand = rs.getString("brand");
                String model = rs.getString("model");
                int year = rs.getInt("year");
                double price = rs.getDouble("price_per_day");
                int availInt = rs.getInt("availability"); // 1 or 0
                if (availInt == 1) {
                    found = true;
                    System.out.println(carId + " - " + brand + " " + model + " (" + year + ") - $" + price + "/day");
                }
            }
            if (!found) {
                System.out.println("No cars available right now.");
            }
        } catch (SQLException e) {
            System.out.println("Error reading Cars: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void addCar(Connection conn, Scanner scanner) {
        try {
            System.out.print("Enter Model: ");
            String model = scanner.nextLine().trim();

            System.out.print("Enter Brand: ");
            String brand = scanner.nextLine().trim();

            int year;
            while (true) {
                System.out.print("Enter Year: ");
                String yline = scanner.nextLine().trim();
                try {
                    year = Integer.parseInt(yline);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid year. Enter numeric value.");
                }
            }

            double price;
            while (true) {
                System.out.print("Enter Price per Day: ");
                String pline = scanner.nextLine().trim();
                try {
                    price = Double.parseDouble(pline);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price. Enter numeric value.");
                }
            }

            String query = "INSERT INTO Cars (model, brand, year, price_per_day, availability) VALUES (?, ?, ?, ?, 1)";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, model);
                pstmt.setString(2, brand);
                pstmt.setInt(3, year);
                pstmt.setDouble(4, price);
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("Car Added Successfully!");
                } else {
                    System.out.println("Failed to add car.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error adding car: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
