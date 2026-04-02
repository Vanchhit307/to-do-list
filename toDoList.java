package collegeassignment;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class toDoList extends JFrame {

    private DefaultListModel<String> listModel;
    private JList<String> taskList;
    private JTextField taskField;
    private JButton addButton;
    private JButton deleteButton;
    private JButton completeButton;
    private JButton saveButton;
    private JButton loadButton;
    private JLabel statusLabel;
    private JCheckBox showCompletedCheckBox;
    private java.util.List<String> completedTasks;
    private java.util.List<String> activeTasks;

    public toDoList() {
        setTitle("To-Do List Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Initialize data structures
        listModel = new DefaultListModel<>();
        completedTasks = new ArrayList<>();
        activeTasks = new ArrayList<>();

        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Task List Panel
        JPanel listPanel = createTaskListPanel();
        mainPanel.add(listPanel, BorderLayout.CENTER);

        // Input Panel
        JPanel inputPanel = createInputPanel();
        mainPanel.add(inputPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Load saved tasks on startup
        loadTasksFromFile();

        // Add window listener to save on close
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveTasksToFile();
            }
        });
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0, 102, 204));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("My To-Do List", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        statusLabel = new JLabel("Ready", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setForeground(Color.WHITE);

        panel.add(titleLabel, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createTaskListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new TitledBorder("Your Tasks"));

        taskList = new JList<>(listModel);
        taskList.setFont(new Font("Arial", Font.PLAIN, 14));
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setBackground(new Color(255, 255, 255));

        // Add double-click to mark complete
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    completeTask();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel for list operations
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        completeButton = new JButton("Complete");
        completeButton.setBackground(new Color(76, 175, 80));
        completeButton.setForeground(Color.WHITE);
        completeButton.setFocusPainted(false);
        completeButton.addActionListener(e -> completeTask());

        deleteButton = new JButton("Delete");
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> deleteTask());

        buttonPanel.add(completeButton);
        buttonPanel.add(deleteButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new TitledBorder("Add New Task"));

        taskField = new JTextField();
        taskField.setFont(new Font("Arial", Font.PLAIN, 14));
        taskField.addActionListener(e -> addTask());

        addButton = new JButton("Add Task");
        addButton.setBackground(new Color(33, 150, 243));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> addTask());

        // Save/Load Panel
        JPanel saveLoadPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));

        saveButton = new JButton("Save Tasks");
        saveButton.setBackground(new Color(255, 152, 0));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveTasksToFile());

        loadButton = new JButton("Load Tasks");
        loadButton.setBackground(new Color(156, 39, 176));
        loadButton.setForeground(Color.WHITE);
        loadButton.setFocusPainted(false);
        loadButton.addActionListener(e -> loadTasksFromFile());

        showCompletedCheckBox = new JCheckBox("Show Completed Tasks");
        showCompletedCheckBox.setFont(new Font("Arial", Font.PLAIN, 12));
        showCompletedCheckBox.addActionListener(e -> toggleCompletedTasks());

        saveLoadPanel.add(showCompletedCheckBox);
        saveLoadPanel.add(saveButton);
        saveLoadPanel.add(loadButton);

        panel.add(taskField, BorderLayout.CENTER);
        panel.add(addButton, BorderLayout.EAST);
        panel.add(saveLoadPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void addTask() {
        String task = taskField.getText().trim();
        if (task.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a task",
                    "Empty Task",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        listModel.addElement(task);
        activeTasks.add(task);
        taskField.setText("");
        updateStatus("Task added: " + task);
        taskField.requestFocus();
        saveTasksToFile();
    }

    private void deleteTask() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex != -1) {
            String task = listModel.getElementAt(selectedIndex);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete task: " + task + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                listModel.remove(selectedIndex);
                activeTasks.remove(task);
                completedTasks.remove(task);
                updateStatus("Task deleted: " + task);
                saveTasksToFile();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to delete",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void completeTask() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex != -1) {
            String task = listModel.getElementAt(selectedIndex);

            // Check if task is already completed
            if (task.startsWith("✓ ")) {
                JOptionPane.showMessageDialog(this,
                        "This task is already completed!",
                        "Already Completed",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Remove from active list
            listModel.remove(selectedIndex);
            activeTasks.remove(task);

            // Add to completed tasks
            String completedTask = "✓ " + task;
            completedTasks.add(completedTask);

            updateStatus("Task completed: " + task);
            saveTasksToFile();

            // Update display based on checkbox
            toggleCompletedTasks();

            // Show encouragement message
            if (activeTasks.isEmpty() && !showCompletedCheckBox.isSelected()) {
                JOptionPane.showMessageDialog(this,
                        "Congratulations! You've completed all tasks!",
                        "All Done!",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to mark as complete",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void toggleCompletedTasks() {
        listModel.clear();

        if (showCompletedCheckBox.isSelected()) {
            // Show both active and completed tasks
            for (String task : activeTasks) {
                listModel.addElement(task);
            }
            for (String task : completedTasks) {
                listModel.addElement(task);
            }
        } else {
            // Show only active tasks
            for (String task : activeTasks) {
                listModel.addElement(task);
            }
        }
    }

    private void saveTasksToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("todolist.txt"))) {
            // Save active tasks
            writer.write("ACTIVE_TASKS:");
            writer.newLine();
            for (String task : activeTasks) {
                writer.write(task);
                writer.newLine();
            }

            // Save completed tasks
            writer.write("COMPLETED_TASKS:");
            writer.newLine();
            for (String task : completedTasks) {
                writer.write(task);
                writer.newLine();
            }

            updateStatus("Tasks saved successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving tasks: " + e.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTasksFromFile() {
        File file = new File("todolist.txt");
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            activeTasks.clear();
            completedTasks.clear();
            listModel.clear();

            String line;
            String section = "";

            while ((line = reader.readLine()) != null) {
                if (line.equals("ACTIVE_TASKS:")) {
                    section = "ACTIVE";
                } else if (line.equals("COMPLETED_TASKS:")) {
                    section = "COMPLETED";
                } else if (section.equals("ACTIVE")) {
                    activeTasks.add(line);
                    listModel.addElement(line);
                } else if (section.equals("COMPLETED")) {
                    completedTasks.add(line);
                    if (showCompletedCheckBox.isSelected()) {
                        listModel.addElement(line);
                    }
                }
            }

            updateStatus("Tasks loaded successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading tasks: " + e.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
        // Clear status after 3 seconds using Thread instead of Timer
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                SwingUtilities.invokeLater(() -> statusLabel.setText("Ready"));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new toDoList().setVisible(true);
        });
    }
}