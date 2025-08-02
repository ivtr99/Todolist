import java.sql.*;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/todolist";
    private static final String USER = "root";
    private static final String PASS = "Vishnu@123";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    public static void initializeDatabase() {
        String sqlTasks = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," + // MySQL uses AUTO_INCREMENT
                "title VARCHAR(255) NOT NULL," +
                "is_complete BOOLEAN DEFAULT FALSE)"; // MySQL uses TRUE/FALSE

        String sqlSubtasks = "CREATE TABLE IF NOT EXISTS subtasks (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "task_id INT NOT NULL," +
                "description TEXT NOT NULL," +
                "FOREIGN KEY(task_id) REFERENCES tasks(id) ON DELETE CASCADE)";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE DATABASE IF NOT EXISTS todolist");
            stmt.execute("USE todolist");
            stmt.execute(sqlTasks);
            stmt.execute(sqlSubtasks);
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}