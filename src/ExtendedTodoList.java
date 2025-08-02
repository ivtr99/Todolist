import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ExtendedTodoList {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            DatabaseHelper.initializeDatabase();
            showMainMenu();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    private static void showMainMenu() throws SQLException {
        while (true) {
            System.out.println("\n=== TO-DO LIST MANAGER ===");
            System.out.println("1. View All Tasks");
            System.out.println("2. Add New Task");
            System.out.println("3. Edit Task");
            System.out.println("4. Mark Task Complete/Incomplete");
            System.out.println("5. Delete Task");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            int choice = readIntInput();

            switch (choice) {
                case 1 -> viewAllTasks();
                case 2 -> addNewTask();
                case 3 -> editTask();
                case 4 -> toggleTaskCompletion();
                case 5 -> deleteTask();
                case 6 -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    private static void viewAllTasks() throws SQLException {
        List<Task> tasks = TaskDao.getAllTasks();

        if (tasks.isEmpty()) {
            System.out.println("\nNo tasks found!");
            return;
        }

        System.out.println("\n=== YOUR TASKS ===");
        for (Task task : tasks) {
            System.out.printf("%d. %s - %s%n",
                    task.getId(),
                    task.getTitle(),
                    task.isComplete() ? "✓ Completed" : "◯ Pending");

            task.loadSubtasks();
            if (!task.getSubtasks().isEmpty()) {
                System.out.println("   Subtasks:");
                for (int i = 0; i < task.getSubtasks().size(); i++) {
                    System.out.printf("   %d. %s%n", i+1, task.getSubtasks().get(i));
                }
            }
        }
    }
    private static void addNewTask() throws SQLException {
        System.out.println("\n=== ADD NEW TASK ===");
        System.out.print("Enter task title: ");
        String title = scanner.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Task title cannot be empty!");
            return;
        }

        int taskId = TaskDao.addTask(title);
        System.out.println("Task added successfully with ID: " + taskId);

        // Option to add subtasks immediately
        System.out.print("Add subtasks now? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y")) {
            addSubtasksToTask(taskId);
        }
    }

    private static void addSubtasksToTask(int taskId) throws SQLException {
        Task task = TaskDao.getTaskById(taskId);
        if (task == null) return;

        System.out.println("\nAdding subtasks to: " + task.getTitle());
        while (true) {
            System.out.print("Enter subtask (or 'done' to finish): ");
            String subtask = scanner.nextLine().trim();

            if (subtask.equalsIgnoreCase("done")) break;
            if (subtask.isEmpty()) continue;

            task.addSubtask(subtask);
            System.out.println("Subtask added!");
        }
    }
    private static void editTask() throws SQLException {
        viewAllTasks();
        List<Task> tasks = TaskDao.getAllTasks();
        if (tasks.isEmpty()) return;

        System.out.print("\nEnter task ID to edit: ");
        int taskId = readIntInput();

        Task task = TaskDao.getTaskById(taskId);
        if (task == null) {
            System.out.println("Invalid task ID!");
            return;
        }

        System.out.println("\nEditing Task: " + task.getTitle());
        System.out.println("1. Edit Title");
        System.out.println("2. Manage Subtasks");
        System.out.print("Choose option: ");

        int choice = readIntInput();

        switch (choice) {
            case 1 -> {
                System.out.print("Enter new title: ");
                String newTitle = scanner.nextLine().trim();
                if (!newTitle.isEmpty()) {
                    TaskDao.updateTaskTitle(taskId, newTitle);
                    System.out.println("Title updated!");
                }
            }
            case 2 -> manageSubtasks(task);
            default -> System.out.println("Invalid option!");
        }
    }

    private static void manageSubtasks(Task task) throws SQLException {
        task.loadSubtasks();

        while (true) {
            System.out.println("\n=== SUBTASK MANAGEMENT ===");
            System.out.println("1. Add Subtask");
            System.out.println("2. Edit Subtask");
            System.out.println("3. Remove Subtask");
            System.out.println("4. Back to Task");
            System.out.print("Choose option: ");

            int choice = readIntInput();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter new subtask: ");
                    String subtask = scanner.nextLine().trim();
                    if (!subtask.isEmpty()) {
                        task.addSubtask(subtask);
                        System.out.println("Subtask added!");
                    }
                }

                case 4 -> { return; }
                default -> System.out.println("Invalid option!");
            }
        }
    }

    private static void toggleTaskCompletion() throws SQLException {
        viewAllTasks();
        List<Task> tasks = TaskDao.getAllTasks();
        if (tasks.isEmpty()) return;

        System.out.print("\nEnter task ID to toggle completion: ");
        int taskId = readIntInput();

        Task task = TaskDao.getTaskById(taskId);
        if (task == null) {
            System.out.println("Invalid task ID!");
            return;
        }

        boolean newStatus = !task.isComplete();
        TaskDao.setTaskCompletion(taskId, newStatus);
        System.out.printf("Task marked as %s!%n",
                newStatus ? "COMPLETE" : "INCOMPLETE");
    }


    private static void deleteTask() throws SQLException {
        viewAllTasks();
        List<Task> tasks = TaskDao.getAllTasks();
        if (tasks.isEmpty()) return;

        System.out.print("\nEnter task ID to delete: ");
        int taskId = readIntInput();

        System.out.print("Are you sure? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y")) {
            if (TaskDao.deleteTask(taskId)) {
                System.out.println("Task deleted successfully!");
            } else {
                System.out.println("Failed to delete task!");
            }
        }
    }

    private static int readIntInput() {
        while (true) {
            try {
                int input = Integer.parseInt(scanner.nextLine());
                if (input > 0) return input;
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}


