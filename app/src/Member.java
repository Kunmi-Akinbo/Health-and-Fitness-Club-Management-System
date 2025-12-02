import java.sql.*;
import java.util.Scanner;

public class Member {
    public Connection connection;
    public Scanner scanner;

    public Member(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }
    public void registerMember() {
        try {
            System.out.println("\n=== Member Registration ===");
            System.out.print("Enter name: ");
            String name = scanner.nextLine();
            System.out.print("Enter email address: ");
            String email = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            System.out.print("Enter date of birth (YYYY-MM-DD): ");
            String dob = scanner.nextLine();
            System.out.print("Enter gender: ");
            String gender = scanner.nextLine();
            System.out.print("Enter phone: ");
            String phone = scanner.nextLine();
            String sql = "INSERT INTO Members (name, email_address, password, date_of_birth, gender, phone) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, password);
            statement.setDate(4, Date.valueOf(dob));
            statement.setString(5, gender);
            statement.setString(6, phone);
            int rows = statement.executeUpdate();
            if (rows > 0) {
                System.out.println("Registration completed");
            }
            statement.close();
        } 
        catch (SQLException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    public void manageProfile(int memberID) {
        try {
            System.out.println("\n=== Manage Profile ===");
            System.out.println("1. Update Personal Info");
            System.out.println("2. Add Health Metric");
            System.out.print("Choose option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            if (choice == 1) {
                updateInfo(memberID);
            } 
            else if (choice == 2) {
                addHealthMetric(memberID);
            }
        } 
        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            scanner.nextLine();
        }
    }

    public void updateInfo(int memberID) {
        try {
            System.out.print("Enter new phone: ");
            String phone = scanner.nextLine();
            System.out.print("Enter new email: ");
            String email = scanner.nextLine();
            if (!phone.isEmpty()) {
                String sql = "UPDATE Members SET phone = ? WHERE member_ID = ?";
                PreparedStatement statement = connection.prepareStatement(sql);
                statement.setString(1, phone);
                statement.setInt(2, memberID);
                statement.executeUpdate();
                statement.close();
            }
            if (!email.isEmpty()) {
                String sql = "UPDATE Members SET email_address = ? WHERE member_ID = ?";
                PreparedStatement statement = connection.prepareStatement(sql);
                statement.setString(1, email);
                statement.setInt(2, memberID);
                statement.executeUpdate();
                statement.close();
            }
            System.out.println("Profile updated successfully");
        } 
        catch (SQLException e) {
            System.out.println("Update failed: " + e.getMessage());
        }
    }

    public void addHealthMetric(int memberID) {
        try {
            System.out.print("Enter weight in lbs: ");
            double weight = scanner.nextDouble();
            System.out.print("Enter height in cm: ");
            double height = scanner.nextDouble();
            System.out.print("Enter heart rate in bpm: ");
            int heartRate = scanner.nextInt();
            System.out.print("Enter body fat percentage: ");
            double bodyFat = scanner.nextDouble();
            scanner.nextLine();
            String sql = "INSERT INTO HealthMetrics (member_ID, date_recorded, weight, height, heart_rate, body_fat_percent) VALUES (?, CURRENT_DATE, ?, ?, ?, ?)";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, memberID);
            statement.setDouble(2, weight);
            statement.setDouble(3, height);
            statement.setInt(4, heartRate);
            statement.setDouble(5, bodyFat);
            statement.executeUpdate();
            System.out.println("Health metrics added");
            statement.close();
        } 
        catch (SQLException e) {
            System.out.println("Failed to add health metrics: " + e.getMessage());
        }
    }

    public void displayDashboard(int memberID) {
        try {
            System.out.println("\n=== Dashboard ===");
            String sql = "SELECT * FROM MemberDashboardView WHERE member_ID = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, memberID);
            ResultSet result = statement.executeQuery();
            if (result.next()) {
                System.out.println("Name: " + result.getString("name"));
                System.out.println("Email: " + result.getString("email_address"));
                System.out.println("\nLatest Health Metrics:");
                System.out.println("Date: " + result.getDate("last_metric_date"));
                System.out.println("Weight: " + result.getDouble("weight") + " lbs");
                System.out.println("Body Fat: " + result.getDouble("body_fat_percent") + "%");
                System.out.println("Heart Rate: " + result.getInt("heart_rate") + " bpm");
                System.out.println("Height: " + result.getDouble("height") + " cm");
                System.out.println("\nUpcoming Personal Training Sessions: " + result.getInt("upcoming_sessions"));
                System.out.println("Active Goals: " + result.getInt("active_goals"));
            } 
            else {
                System.out.println("No data found for this member.");
            }
            result.close();
            statement.close();
        } 
        catch (SQLException e) {
            System.out.println("Error displaying dashboard: " + e.getMessage());
        }
    }

    public void bookSession(int memberID) {
        try {
            System.out.println("\n=== Book Personal Training Session ===");
            System.out.print("Enter trainer ID: ");
            int trainerID = scanner.nextInt();
            System.out.print("Enter room ID: ");
            int roomID = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter start time: ");
            String startTime = scanner.nextLine();
            System.out.print("Enter end time: ");
            String endTime = scanner.nextLine();
            String sql = "INSERT INTO PersonalTrainingSessions (member_ID, trainer_ID, room_ID, date, start_time, end_time, status) VALUES (?, ?, ?, ?, ?, ?, 'Scheduled')";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, memberID);
            statement.setInt(2, trainerID);
            statement.setInt(3, roomID);
            statement.setDate(4, Date.valueOf(date));
            statement.setTime(5, Time.valueOf(startTime));
            statement.setTime(6, Time.valueOf(endTime));
            statement.executeUpdate();
            System.out.println("Session booked successfully");
            statement.close();
        } 
        catch (SQLException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }
}