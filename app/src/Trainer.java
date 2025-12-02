import java.sql.*;
import java.util.Scanner;

public class Trainer {
    public Connection connection;
    public Scanner scanner;

    public Trainer(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void viewSchedule(int trainerID) {
        try {
            System.out.println("\n=== Trainer Schedule ===");
            System.out.println("\nPersonal Training Sessions:");
            String sqlSessions = "SELECT pts.session_ID, m.name AS member_name, r.name, pts.date, pts.start_time, pts.end_time, pts.status " + "FROM PersonalTrainingSessions pts " + "JOIN Members m ON pts.member_ID = m.member_ID " + "JOIN Rooms r ON pts.room_ID = r.room_ID " + "WHERE pts.trainer_ID = ? AND pts.date >= CURRENT_DATE " + "ORDER BY pts.date, pts.start_time";
            PreparedStatement statementSessions = connection.prepareStatement(sqlSessions);
            statementSessions.setInt(1, trainerID);
            ResultSet resultSessions = statementSessions.executeQuery();
            boolean hasSessions = false;
            while (resultSessions.next()) {
                hasSessions = true;
                System.out.println("Session ID: " + resultSessions.getInt("session_ID"));
                System.out.println("Member: " + resultSessions.getString("member_name"));
                System.out.println("Room: " + resultSessions.getString("name"));
                System.out.println("Date: " + resultSessions.getDate("date"));
                System.out.println("Time: " + resultSessions.getTime("start_time") + " - " + resultSessions.getTime("end_time"));
                System.out.println("Status: " + resultSessions.getString("status"));
            }
            if (!hasSessions) {
                System.out.println("No upcoming sessions.");
            }
            resultSessions.close();
            statementSessions.close();
            System.out.println("\nGroup Fitness Classes:");
            String sqlClasses = "SELECT class_ID, name, room_ID, date, start_time, end_time, capacity " + "FROM GroupFitnessClasses " + "WHERE trainer_ID = ? AND date >= CURRENT_DATE " + "ORDER BY date, start_time";
            PreparedStatement statementClasses = connection.prepareStatement(sqlClasses);
            statementClasses.setInt(1, trainerID);
            ResultSet resultClasses = statementClasses.executeQuery();
            boolean hasClasses = false;
            while (resultClasses.next()) {
                hasClasses = true;
                System.out.println("Class ID: " + resultClasses.getInt("class_ID"));
                System.out.println("Name: " + resultClasses.getString("name"));
                System.out.println("Room ID: " + resultClasses.getInt("room_ID"));
                System.out.println("Date: " + resultClasses.getDate("date"));
                System.out.println("Time: " + resultClasses.getTime("start_time") + " - " + resultClasses.getTime("end_time"));
                System.out.println("Capacity: " + resultClasses.getInt("capacity"));
            }
            if (!hasClasses) {
                System.out.println("No upcoming classes.");
            }
            resultClasses.close();
            statementClasses.close();
        } 
        catch (SQLException e) {
            System.out.println("Error viewing schedule: " + e.getMessage());
        }
    }

    public void searchMember() {
        try {
            System.out.println("\n=== Member Search ===");
            System.out.print("Enter member name: ");
            String searchName = scanner.nextLine();
            String sql = "SELECT m.member_ID, m.name, m.email_address, m.phone, " + "hm.weight, hm.body_fat_percent, hm.heart_rate, hm.date_recorded, " + "fg.category, fg.target " + "FROM Members m " + "LEFT JOIN HealthMetrics hm ON m.member_ID = hm.member_ID " + "LEFT JOIN FitnessGoals fg ON m.member_ID = fg.member_ID " + "WHERE LOWER(m.name) LIKE LOWER(?) " + "AND (hm.date_recorded = (SELECT MAX(date_recorded) FROM HealthMetrics WHERE member_ID = m.member_ID) OR hm.date_recorded IS NULL)";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, "%" + searchName + "%");
            ResultSet result = statement.executeQuery();
            boolean isFound = false;
            while (result.next()) {
                isFound = true;
                System.out.println("\nMember Found: ");
                System.out.println("ID: " + result.getInt("member_ID"));
                System.out.println("Name: " + result.getString("name"));
                System.out.println("Email: " + result.getString("email_address"));
                System.out.println("Phone: " + result.getString("phone"));
                System.out.println("\nLatest Health Metrics:");
                if (result.getDate("date_recorded") != null) {
                    System.out.println("Date: " + result.getDate("date_recorded"));
                    System.out.println("Weight: " + result.getDouble("weight") + " kg");
                    System.out.println("Body Fat: " + result.getDouble("body_fat_percent") + "%");
                    System.out.println("Heart Rate: " + result.getInt("heart_rate") + " bpm");
                } 
                else {
                    System.out.println("No health metrics recorded yet.");
                }
                System.out.println("\nCurrent Goal:");
                if (result.getString("category") != null) {
                    System.out.println("Type: " + result.getString("category"));
                    System.out.println("Target: " + result.getDouble("target"));
                } 
                else {
                    System.out.println("No active goals.");
                }
            }
            if (!isFound) {
                System.out.println("No members found with that name.");
            }
            result.close();
            statement.close();
        }
        catch (SQLException e) {
            System.out.println("Error finding member: " + e.getMessage());
        }
    }
}
