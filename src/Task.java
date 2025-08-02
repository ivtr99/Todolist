import java.sql.*;
import java.util.ArrayList;

public class Task {
    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ArrayList<String> getSubtasks() {
        return subtasks;
    }

    public void setSubtasks(ArrayList<String> subtasks) {
        this.subtasks = subtasks;
    }

    private void setComplete(boolean b) {
        isComplete = b;
    }

    public int getId() {
        return id;
    }

    public boolean isComplete() {
        return isComplete;
    }


    private int id;
    private String title;
    private ArrayList<String> subtasks;
    private boolean isComplete;

    // Constructor for new task (not yet in database)
    public Task(String title) {
        this.title = title;
        this.subtasks = new ArrayList<>();
        this.isComplete = false;
    }

    // Constructor for existing task (from database)
    public Task(int id, String title, boolean isComplete) {
        this.id = id;
        this.title = title;
        this.isComplete = isComplete;
        this.subtasks = new ArrayList<>();
    }

    // Save task to database
    public void save() throws SQLException {
        String sql = "INSERT INTO tasks(title) VALUES(?)";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, title);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                }
            }
        }
    }

    // Load subtasks from database
    public void loadSubtasks() throws SQLException {
        String sql = "SELECT description FROM subtasks WHERE task_id = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    subtasks.add(rs.getString("description"));
                }
            }
        }
    }

    // Add subtask to database
    public void addSubtask(String subtask) throws SQLException {
        String sql = "INSERT INTO subtasks(task_id, description) VALUES(?, ?)";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setString(2, subtask);
            pstmt.executeUpdate();
            subtasks.add(subtask);
        }
    }
    public void markComplete(boolean complete) throws SQLException {
        String sql = "UPDATE tasks SET is_complete = ? WHERE id = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, complete);
            pstmt.setInt(2, this.id);
            pstmt.executeUpdate();
            this.isComplete = complete;
        }
    }

    // REMOVE SUBTASK
    public void removeSubtask(int subtaskIndex) throws SQLException {
        if (subtaskIndex < 0 || subtaskIndex >= subtasks.size()) {
            throw new IllegalArgumentException("Invalid subtask index");
        }

        String sql = "DELETE FROM subtasks WHERE task_id = ? AND description = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, this.id);
            pstmt.setString(2, subtasks.get(subtaskIndex));
            pstmt.executeUpdate();
            subtasks.remove(subtaskIndex);
        }
    }
    // Other methods remain the same...
}