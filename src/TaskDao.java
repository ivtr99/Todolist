import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDao {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/todolist";
    private static final String USER = "root";
    private static final String PASS = "Password1";
    // Initialize database driver
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }

    // Get database connection
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    // Add a new task
    public static int addTask(String title) throws SQLException {
        String sql = "INSERT INTO tasks(title) VALUES(?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, title);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to add task, no ID obtained");
    }

    // Get all tasks
    public static List<Task> getAllTasks() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT id, title, is_complete FROM tasks ORDER BY id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getBoolean("is_complete")
                ));
            }
        }
        return tasks;
    }

    // Get single task by ID
    public static Task getTaskById(int taskId) throws SQLException {
        String sql = "SELECT id, title, is_complete FROM tasks WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Task(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getBoolean("is_complete")
                    );
                }
            }
        }
        return null;
    }

    // Update task title
    public static boolean updateTaskTitle(int taskId, String newTitle) throws SQLException {
        String sql = "UPDATE tasks SET title = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newTitle);
            pstmt.setInt(2, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Toggle task completion status
    public static boolean setTaskCompletion(int taskId, boolean complete) throws SQLException {
        String sql = "UPDATE tasks SET is_complete = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBoolean(1, complete);
            pstmt.setInt(2, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Delete a task
    public static boolean deleteTask(int taskId) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Add subtask to a task
    public static void addSubtask(int taskId, String description) throws SQLException {
        String sql = "INSERT INTO subtasks(task_id, description) VALUES(?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.setString(2, description);
            pstmt.executeUpdate();
        }
    }

    // Get all subtasks for a task
    public static List<String> getSubtasks(int taskId) throws SQLException {
        List<String> subtasks = new ArrayList<>();
        String sql = "SELECT description FROM subtasks WHERE task_id = ? ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    subtasks.add(rs.getString("description"));
                }
            }
        }
        return subtasks;
    }

    // Update a subtask
    public static boolean updateSubtask(int taskId, int subtaskIndex, String newDescription) throws SQLException {
        // First get the subtask ID
        String subtaskId = getSubtaskIdByIndex(taskId, subtaskIndex);
        if (subtaskId == null) return false;

        String sql = "UPDATE subtasks SET description = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newDescription);
            pstmt.setString(2, subtaskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Delete a subtask
    public static boolean deleteSubtask(int taskId, int subtaskIndex) throws SQLException {
        // First get the subtask ID
        String subtaskId = getSubtaskIdByIndex(taskId, subtaskIndex);
        if (subtaskId == null) return false;

        String sql = "DELETE FROM subtasks WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, subtaskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Helper method to get subtask ID by its index
    private static String getSubtaskIdByIndex(int taskId, int index) throws SQLException {
        String sql = "SELECT id FROM subtasks WHERE task_id = ? ORDER BY id LIMIT 1 OFFSET ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.setInt(2, index - 1); // Convert to 0-based index
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("id");
                }
            }
        }
        return null;
    }
}