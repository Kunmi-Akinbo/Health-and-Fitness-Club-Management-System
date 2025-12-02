import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            System.out.println("Connection failed");
            return;
        }
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;
        while (isRunning) {
            System.out.println("\n=== Health & Fitness Club Management System ===");
            System.out.println("1. Member");
            System.out.println("2. Trainer");
            System.out.println("3. Admin");
            System.out.println("4. Exit");
            System.out.print("Select user type: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1:
                    memberMenu(connection, scanner);
                    break;
                case 2:
                    trainerMenu(connection, scanner);
                    break;
                case 3:
                    adminMenu(connection, scanner);
                    break;
                case 4:
                    isRunning = false;
                    System.out.println("Exiting...");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
        scanner.close();
        DatabaseConnection.closeConnection(connection);
    }

    public static void memberMenu(Connection connection, Scanner scanner) {
        Member member = new Member(connection, scanner);
        System.out.println("\n=== Member ===");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.print("Choose option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice == 1) {
            member.registerMember();
            return;
        }
        System.out.print("Enter member ID: ");
        int memberID = scanner.nextInt();
        scanner.nextLine();
        if (!validateMember(connection, memberID, scanner)) {
            System.out.println("Authentication failed.");
            return;
        }
        boolean isMemberActive = true;
        while (isMemberActive) {
            System.out.println("\n=== Member ===");
            System.out.println("1. View Dashboard");
            System.out.println("2. Manage Profile");
            System.out.println("3. Book Personal Training Session");
            System.out.println("4. Logout");
            System.out.print("Choose option: ");
            int operation = scanner.nextInt();
            scanner.nextLine();
            switch (operation) {
                case 1:
                    member.displayDashboard(memberID);
                    break;
                case 2:
                    member.manageProfile(memberID);
                    break;
                case 3:
                    member.bookSession(memberID);
                    break;
                case 4:
                    isMemberActive = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public static void trainerMenu(Connection connection, Scanner scanner) {
        Trainer trainer = new Trainer(connection, scanner);
        System.out.print("Enter trainer ID: ");
        int trainerID = scanner.nextInt();
        scanner.nextLine();
        if (!validateTrainer(connection, trainerID, scanner)) {
            System.out.println("Authentication failed.");
            return;
        }
        boolean isTrainerActive = true;
        while (isTrainerActive) {
            System.out.println("\n=== Trainer ===");
            System.out.println("1. View Schedule");
            System.out.println("2. Member Search");
            System.out.println("3. Logout");
            System.out.print("Choose option: ");
            int operation = scanner.nextInt();
            scanner.nextLine();
            switch (operation) {
                case 1:
                    trainer.viewSchedule(trainerID);
                    break;
                case 2:
                    trainer.searchMember();
                    break;
                case 3:
                    isTrainerActive = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public static void adminMenu(Connection connection, Scanner scanner) {
        Admin admin = new Admin(connection, scanner);
        System.out.print("Enter admin ID: ");
        int adminID = scanner.nextInt();
        scanner.nextLine();
        if (!validateAdmin(connection, adminID, scanner)) {
            System.out.println("Authentication failed.");
            return;
        }
        boolean isAdminActive = true;
        while (isAdminActive) {
            System.out.println("\n=== Admin ===");
            System.out.println("1. Manage Classes");
            System.out.println("2. View Bookings");
            System.out.println("3. Logout");
            System.out.print("Choose option: ");
            int operation = scanner.nextInt();
            scanner.nextLine();
            switch (operation) {
                case 1:
                    admin.manageClasses();
                    break;
                case 2:
                    admin.manageRoomBookings();
                    break;
                case 3:
                    isAdminActive = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public static boolean validateMember(Connection connection, int memberID, Scanner scanner) {
        try {
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            String sql = "SELECT * FROM Members WHERE member_ID = ? AND password = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, memberID);
            statement.setString(2, password);
            ResultSet result = statement.executeQuery();
            boolean isValidated = result.next();
            result.close();
            statement.close();
            if (isValidated) {
                System.out.println("Login successful");
            }
            return isValidated;
        } 
        catch (SQLException e) {
            System.out.println("Authentication error: " + e.getMessage());
            return false;
        }
    }

    public static boolean validateTrainer(Connection connection, int trainerID, Scanner scanner) {
        try {
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            String sql = "SELECT * FROM Trainers WHERE trainer_ID = ? AND password = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, trainerID);
            statement.setString(2, password);
            ResultSet result = statement.executeQuery();
            boolean isValidated = result.next();
            result.close();
            statement.close();
            if (isValidated) {
                System.out.println("Login successful");
            }
            return isValidated;
        } 
        catch (SQLException e) {
            System.out.println("Authentication error: " + e.getMessage());
            return false;
        }
    }

    public static boolean validateAdmin(Connection connection, int adminID, Scanner scanner) {
        try {
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            String sql = "SELECT * FROM Admins WHERE admin_ID = ? AND password = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, adminID);
            statement.setString(2, password);
            ResultSet result = statement.executeQuery();
            boolean isValidated = result.next();
            result.close();
            statement.close();
            if (isValidated) {
                System.out.println("Login successful");
            }
            return isValidated;
        } 
        catch (SQLException e) {
            System.out.println("Authentication error: " + e.getMessage());
            return false;
        }
    }
}
