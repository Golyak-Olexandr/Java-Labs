package ua.laba11;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public final class Main {
    private static final Scanner INPUT = new Scanner(System.in);

    private Main() {}

    public static void main(String[] args) {
        try (Connection connection = DatabaseConnection.open()) {
            System.out.println("Connected to PostgreSQL.");
            runMenu(connection);
        } catch (java.io.IOException e) {
            System.err.println(e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database connection or query failed: " + e.getMessage());
            System.err.println("Check that PostgreSQL is running, schema.sql was executed, and db.properties is correct.");
        }
    }

    private static void runMenu(Connection connection) throws SQLException {
        while (true) {
            System.out.println("\n--- Company database ---");
            System.out.println("1. List all employees");
            System.out.println("2. List all tasks");
            System.out.println("3. List employees in a department");
            System.out.println("4. Add a task for an employee");
            System.out.println("5. List tasks for an employee");
            System.out.println("6. Delete an employee");
            System.out.println("0. Exit");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> listEmployees(connection);
                case 2 -> listTasks(connection);
                case 3 -> listDepartmentEmployees(connection, readInt("Department ID: "));
                case 4 -> addTask(connection);
                case 5 -> listEmployeeTasks(connection, readInt("Employee ID: "));
                case 6 -> deleteEmployee(connection, readInt("Employee ID to delete: "));
                case 0 -> { System.out.println("Goodbye."); return; }
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException e) { System.out.println("Enter a whole number."); }
        }
    }

    private static void listEmployees(Connection connection) throws SQLException {
        String sql = "SELECT e.employee_id, e.surname, e.first_name, e.position, d.name AS department " +
                "FROM employees e JOIN departments d USING (department_id) ORDER BY e.employee_id";
        try (Statement statement = connection.createStatement(); ResultSet rows = statement.executeQuery(sql)) {
            System.out.println("ID | Surname | First name | Position | Department");
            while (rows.next()) System.out.printf("%d | %s | %s | %s | %s%n", rows.getInt("employee_id"),
                    rows.getString("surname"), rows.getString("first_name"), valueOrDash(rows.getString("position")), rows.getString("department").trim());
        }
    }

    private static void listTasks(Connection connection) throws SQLException {
        String sql = "SELECT t.task_id, t.description, e.employee_id, e.surname, e.first_name " +
                "FROM tasks t JOIN employees e USING (employee_id) ORDER BY t.task_id";
        try (Statement statement = connection.createStatement(); ResultSet rows = statement.executeQuery(sql)) {
            System.out.println("Task ID | Description | Employee");
            while (rows.next()) System.out.printf("%d | %s | %s %s (ID %d)%n", rows.getInt("task_id"),
                    rows.getString("description"), rows.getString("first_name"), rows.getString("surname"), rows.getInt("employee_id"));
        }
    }

    private static void listDepartmentEmployees(Connection connection, int departmentId) throws SQLException {
        String sql = "SELECT e.employee_id, e.surname, e.first_name, e.position, d.name AS department " +
                "FROM employees e JOIN departments d USING (department_id) WHERE d.department_id = ? ORDER BY e.employee_id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, departmentId);
            try (ResultSet rows = statement.executeQuery()) {
                boolean found = false;
                while (rows.next()) {
                    found = true;
                    System.out.printf("%d | %s %s | %s | %s%n", rows.getInt("employee_id"), rows.getString("first_name"),
                            rows.getString("surname"), valueOrDash(rows.getString("position")), rows.getString("department").trim());
                }
                if (!found) System.out.println("No employees found for department ID " + departmentId + ".");
            }
        }
    }

    private static void addTask(Connection connection) throws SQLException {
        int employeeId = readInt("Employee ID: ");
        System.out.print("Task description (up to 50 characters): ");
        String description = INPUT.nextLine().trim();
        if (description.isEmpty() || description.length() > 50) {
            System.out.println("Description must contain 1 to 50 characters.");
            return;
        }
        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?) RETURNING task_id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, description);
            statement.setInt(2, employeeId);
            try (ResultSet row = statement.executeQuery()) {
                row.next();
                System.out.println("Task added with ID " + row.getInt(1) + ".");
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) System.out.println("No employee exists with ID " + employeeId + ".");
            else throw e;
        }
    }

    private static void listEmployeeTasks(Connection connection, int employeeId) throws SQLException {
        String sql = "SELECT t.task_id, t.description FROM tasks t WHERE t.employee_id = ? ORDER BY t.task_id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            try (ResultSet rows = statement.executeQuery()) {
                boolean found = false;
                while (rows.next()) {
                    found = true;
                    System.out.printf("%d | %s%n", rows.getInt("task_id"), rows.getString("description"));
                }
                if (!found) System.out.println("No tasks found for employee ID " + employeeId + ".");
            }
        }
    }

    private static void deleteEmployee(Connection connection, int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            int deleted = statement.executeUpdate();
            if (deleted == 0) System.out.println("No employee found with ID " + employeeId + ".");
            else System.out.println("Employee deleted. Their assigned tasks were deleted too.");
        }
    }

    private static String valueOrDash(String value) { return value == null ? "-" : value; }
}
