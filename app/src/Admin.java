import java.sql.*;
import java.util.Scanner;

public class Admin {
    public Connection connection;
    public Scanner scanner;

    public Admin(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void manageClasses() {
        try {
            System.out.println("\n=== Manage Classes ===");
            System.out.println("1. Create New Class");
            System.out.println("2. Update Class");
            System.out.println("3. View All Classes");
            System.out.print("Choose option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1:
                    createClass();
                    break;
                case 2:
                    updateClass();
                    break;
                case 3:
                    viewAllClasses();
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        } 
        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            scanner.nextLine();
        }
    }

    public void createClass() {
        try {
            System.out.println("\n=== Create New Class ===");
            System.out.print("Enter class name: ");
            String name = scanner.nextLine();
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
            System.out.print("Enter capacity: ");
            int capacity = scanner.nextInt();
            scanner.nextLine();
            String sql = "INSERT INTO GroupFitnessClasses (name, trainer_ID, room_ID, date, start_time, end_time, capacity) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, name);
            statement.setInt(2, trainerID);
            statement.setInt(3, roomID);
            statement.setDate(4, Date.valueOf(date));
            statement.setTime(5, Time.valueOf(startTime));
            statement.setTime(6, Time.valueOf(endTime));
            statement.setInt(7, capacity);
            statement.executeUpdate();
            System.out.println("Class successfully created");
            statement.close();
        } 
        catch (SQLException e) {
            System.out.println("Failed to create class: " + e.getMessage());
        }
    }

    public void updateClass() {
        try {
            System.out.println("\n=== Update Class ===");
            System.out.print("Enter class ID: ");
            int classID = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter new date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter new capacity: ");
            int capacity = scanner.nextInt();
            scanner.nextLine();
            if (!date.isEmpty()) {
                String sql = "UPDATE GroupFitnessClasses SET date = ? WHERE class_ID = ?";
                PreparedStatement statement = connection.prepareStatement(sql);
                statement.setDate(1, Date.valueOf(date));
                statement.setInt(2, classID);
                statement.executeUpdate();
                statement.close();
            }
            if (capacity > 0) {
                String sql = "UPDATE GroupFitnessClasses SET capacity = ? WHERE class_ID = ?";
                PreparedStatement statement = connection.prepareStatement(sql);
                statement.setInt(1, capacity);
                statement.setInt(2, classID);
                statement.executeUpdate();
                statement.close();
            }
            System.out.println("Class successfully updated");
        } 
        catch (SQLException e) {
            System.out.println("Failed to update class: " + e.getMessage());
        }
    }

    public void viewAllClasses() {
        try {
            System.out.println("\n=== All Classes ===");
            String sql = "SELECT c.class_ID, c.name, t.name AS trainer_name, r.name, c.date, c.start_time, c.end_time, c.capacity " + "FROM GroupFitnessClasses c " + "JOIN Trainers t ON c.trainer_ID = t.trainer_ID " + "JOIN Rooms r ON c.room_ID = r.room_ID " + "ORDER BY c.date, c.start_time";
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(sql);
            while (result.next()) {
                System.out.println("\nClass ID: " + result.getInt("class_ID"));
                System.out.println("Name: " + result.getString("name"));
                System.out.println("Trainer: " + result.getString("trainer_name"));
                System.out.println("Room: " + result.getString("name"));
                System.out.println("Date: " + result.getDate("date"));
                System.out.println("Time: " + result.getTime("start_time") + " - " + result.getTime("end_time"));
                System.out.println("Capacity: " + result.getInt("capacity"));
            }
            result.close();
            statement.close();
        }
        catch (SQLException e) {
            System.out.println("Error viewing classes: " + e.getMessage());
        }
    }

    public void manageRoomBookings() {
        try {
            System.out.println("\n=== Manage Room Bookings ===");
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.println("\n=== Personal Training Sessions ===");
            String sqlSessions = "SELECT pts.session_ID, m.name AS member_name, t.name AS trainer_name, r.name, pts.start_time, pts.end_time, pts.status " + "FROM PersonalTrainingSessions pts " + "JOIN Members m ON pts.member_ID = m.member_ID " + "JOIN Trainers t ON pts.trainer_ID = t.trainer_ID " + "JOIN Rooms r ON pts.room_ID = r.room_ID " + "WHERE pts.date = ? " + "ORDER BY r.name, pts.start_time";
            PreparedStatement statementSessions = connection.prepareStatement(sqlSessions);
            statementSessions.setDate(1, Date.valueOf(date));
            ResultSet resultSessions = statementSessions.executeQuery();
            boolean hasSessions = false;
            while (resultSessions.next()) {
                hasSessions = true;
                System.out.println("Session ID: " + resultSessions.getInt("session_ID"));
                System.out.println("Room: " + resultSessions.getString("name"));
                System.out.println("Member: " + resultSessions.getString("member_name"));
                System.out.println("Trainer: " + resultSessions.getString("trainer_name"));
                System.out.println("Time: " + resultSessions.getTime("start_time") + " - " + resultSessions.getTime("end_time"));
                System.out.println("Status: " + resultSessions.getString("status"));
            }
            if (!hasSessions) {
                System.out.println("No sessions booked.");
            }
            resultSessions.close();
            statementSessions.close();
            System.out.println("\n=== Group Fitness Classes ===");
            String sqlClasses = "SELECT c.class_ID, c.name, t.name AS trainer_name, r.name, c.start_time, c.end_time, c.capacity " + "FROM GroupFitnessClasses c " + "JOIN Trainers t ON c.trainer_ID = t.trainer_ID " + "JOIN Rooms r ON c.room_ID = r.room_ID " + "WHERE c.date = ? " + "ORDER BY r.name, c.start_time";
            PreparedStatement statementClasses = connection.prepareStatement(sqlClasses);
            statementClasses.setDate(1, Date.valueOf(date));
            ResultSet resultClasses = statementClasses.executeQuery();
            boolean hasClasses = false;
            while (resultClasses.next()) {
                hasClasses = true;
                System.out.println("Class ID: " + resultClasses.getInt("class_ID"));
                System.out.println("Name: " + resultClasses.getString("name"));
                System.out.println("Room: " + resultClasses.getString("name"));
                System.out.println("Trainer: " + resultClasses.getString("trainer_name"));
                System.out.println("Time: " + resultClasses.getTime("start_time") + " - " + resultClasses.getTime("end_time"));
                System.out.println("Capacity: " + resultClasses.getInt("capacity"));
            }
            if (!hasClasses) {
                System.out.println("No classes scheduled.");
            }
            resultClasses.close();
            statementClasses.close();
        }
        catch (SQLException e) {
            System.out.println("Error viewing bookings: " + e.getMessage());
        }
    }
}
