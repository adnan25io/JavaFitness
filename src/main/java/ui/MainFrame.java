package ui;

import dao.MemberDAO;
import dao.WorkoutDAO;
import model.Member;
import model.Workout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;

// Main application window for the fitness tracker UI.
public class MainFrame extends JFrame {
    // Data access objects for members and workouts.
    private final MemberDAO memberDAO = new MemberDAO();
    private final WorkoutDAO workoutDAO = new WorkoutDAO();

    // Member input fields.
    private final JTextField memberNameField = new JTextField();
    private final JTextField memberAgeField = new JTextField();
    private final JTextField memberGoalField = new JTextField();

    // Workout input fields.
    private final JComboBox<Member> memberComboBox = new JComboBox<>();
    private final JTextField workoutTypeField = new JTextField();
    private final JTextField workoutDurationField = new JTextField();
    private final JTextField workoutCaloriesField = new JTextField();

    // Filter selection for workout table.
    private final JComboBox<Object> filterMemberComboBox = new JComboBox<>();

    // Table model and view for workouts.
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Member", "Type", "Duration (min)", "Calories"}, 0
    );
    private final JTable workoutTable = new JTable(tableModel);

    // Summary labels for workout statistics.
    private final JLabel totalCaloriesLabel = new JLabel("Total Calories: 0", SwingConstants.CENTER);
    private final JLabel totalWorkoutsLabel = new JLabel("Total Workouts: 0", SwingConstants.CENTER);
    private final JLabel averageCaloriesLabel = new JLabel("Avg Calories/Workout: 0", SwingConstants.CENTER);

    // Formatting and constants.
    private final DecimalFormat decimalFormat = new DecimalFormat("0.0");
    private static final String ALL_MEMBERS = "All Members";

    // Build the main window and load initial data.
    public MainFrame() {
        setTitle("Fitness Tracker");
        setSize(860, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Root layout and header.
        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        rootPanel.setBackground(new Color(246, 249, 252));

        JLabel header = new JLabel("Fitness Tracker Dashboard", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(new Color(30, 42, 56));
        header.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        rootPanel.add(header, BorderLayout.NORTH);

        // Tabbed content area.
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Add Member", buildAddMemberPanel());
        tabbedPane.addTab("Add Workout", buildAddWorkoutPanel());
        tabbedPane.addTab("View Workouts", buildViewWorkoutPanel());
        rootPanel.add(tabbedPane, BorderLayout.CENTER);

        add(rootPanel);

        // Initial data population.
        loadMembers();
        loadWorkoutTable();
        loadSummaryStats();
    }

    // Panel for adding a new member.
    private JPanel buildAddMemberPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Form layout and save action.
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);

        JButton saveButton = new JButton("Save Member");
        stylePrimaryButton(saveButton);
        saveButton.addActionListener(e -> addMember());

        formPanel.add(new JLabel("Name:"));
        formPanel.add(memberNameField);
        formPanel.add(new JLabel("Age:"));
        formPanel.add(memberAgeField);
        formPanel.add(new JLabel("Goal:"));
        formPanel.add(memberGoalField);
        formPanel.add(new JLabel());
        formPanel.add(saveButton);

        // Input field styling.
        styleInput(memberNameField);
        styleInput(memberAgeField);
        styleInput(memberGoalField);

        panel.add(formPanel, BorderLayout.NORTH);
        return panel;
    }

    // Panel for adding a workout linked to a member.
    private JPanel buildAddWorkoutPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Form layout and save action.
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);

        JButton saveButton = new JButton("Save Workout");
        stylePrimaryButton(saveButton);
        saveButton.addActionListener(e -> addWorkout());

        formPanel.add(new JLabel("Member:"));
        formPanel.add(memberComboBox);
        formPanel.add(new JLabel("Type (Cardio/Strength):"));
        formPanel.add(workoutTypeField);
        formPanel.add(new JLabel("Duration (minutes):"));
        formPanel.add(workoutDurationField);
        formPanel.add(new JLabel("Calories:"));
        formPanel.add(workoutCaloriesField);
        formPanel.add(new JLabel());
        formPanel.add(saveButton);

        // Input field styling.
        styleInput(workoutTypeField);
        styleInput(workoutDurationField);
        styleInput(workoutCaloriesField);
        memberComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panel.add(formPanel, BorderLayout.NORTH);
        return panel;
    }

    // Panel for viewing workouts with filter, actions, and stats.
    private JPanel buildViewWorkoutPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Filter and actions row.
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topPanel.setBackground(Color.WHITE);

        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton refreshButton = new JButton("Refresh");
        stylePrimaryButton(refreshButton);
        refreshButton.addActionListener(e -> refreshWorkoutView());

        JButton deleteButton = new JButton("Delete Selected");
        styleDangerButton(deleteButton);
        deleteButton.addActionListener(e -> deleteSelectedWorkout());

        filterMemberComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterMemberComboBox.setPreferredSize(new Dimension(190, 30));
        filterMemberComboBox.addActionListener(e -> loadWorkoutTable());

        topPanel.add(filterLabel);
        topPanel.add(filterMemberComboBox);
        topPanel.add(refreshButton);
        topPanel.add(deleteButton);

        // Table styling.
        workoutTable.setRowHeight(24);
        workoutTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        workoutTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        workoutTable.setSelectionBackground(new Color(210, 231, 255));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(workoutTable), BorderLayout.CENTER);
        panel.add(buildStatsPanel(), BorderLayout.SOUTH);
        return panel;
    }

    // Summary stats bar shown below the workout table.
    private JPanel buildStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        // Consistent styling for stat labels.
        styleStatLabel(totalWorkoutsLabel);
        styleStatLabel(totalCaloriesLabel);
        styleStatLabel(averageCaloriesLabel);

        statsPanel.add(totalWorkoutsLabel);
        statsPanel.add(totalCaloriesLabel);
        statsPanel.add(averageCaloriesLabel);
        return statsPanel;
    }

    // Validate input and persist a new member.
    private void addMember() {
        String name = memberNameField.getText().trim();
        String ageText = memberAgeField.getText().trim();
        String goal = memberGoalField.getText().trim();

        if (name.isEmpty() || ageText.isEmpty() || goal.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all member fields.");
            return;
        }

        try {
            int age = Integer.parseInt(ageText);
            Member member = new Member(name, age, goal);
            memberDAO.addMember(member);

            memberNameField.setText("");
            memberAgeField.setText("");
            memberGoalField.setText("");

            loadMembers();
            JOptionPane.showMessageDialog(this, "Member saved.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a number.");
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    // Validate input and persist a new workout.
    private void addWorkout() {
        Member selectedMember = (Member) memberComboBox.getSelectedItem();
        String type = workoutTypeField.getText().trim();
        String durationText = workoutDurationField.getText().trim();
        String caloriesText = workoutCaloriesField.getText().trim();

        if (selectedMember == null || type.isEmpty() || durationText.isEmpty() || caloriesText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all workout fields.");
            return;
        }

        try {
            int duration = Integer.parseInt(durationText);
            int calories = Integer.parseInt(caloriesText);

            Workout workout = new Workout(selectedMember.getId(), type, duration, calories);
            workoutDAO.addWorkout(workout);

            workoutTypeField.setText("");
            workoutDurationField.setText("");
            workoutCaloriesField.setText("");

            refreshWorkoutView();
            JOptionPane.showMessageDialog(this, "Workout saved.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Duration and Calories must be numbers.");
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    // Load members into the add-workout combo box and filter list.
    private void loadMembers() {
        try {
            List<Member> members = memberDAO.getAllMembers();

            memberComboBox.removeAllItems();
            filterMemberComboBox.removeAllItems();
            filterMemberComboBox.addItem(ALL_MEMBERS);

            for (Member member : members) {
                memberComboBox.addItem(member);
                filterMemberComboBox.addItem(member);
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    // Load workouts into the table, optionally filtered by member.
    private void loadWorkoutTable() {
        tableModel.setRowCount(0);
        try {
            Object selectedFilter = filterMemberComboBox.getSelectedItem();
            List<Object[]> rows;
            if (selectedFilter instanceof Member member) {
                rows = workoutDAO.getWorkoutRowsByMember(member.getId());
            } else {
                rows = workoutDAO.getAllWorkoutRows();
            }

            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    // Fetch and display the aggregated workout statistics.
    private void loadSummaryStats() {
        try {
            int totalWorkouts = workoutDAO.getTotalWorkouts();
            int totalCalories = workoutDAO.getTotalCalories();
            double avgCalories = workoutDAO.getAverageCalories();

            totalWorkoutsLabel.setText("Total Workouts: " + totalWorkouts);
            totalCaloriesLabel.setText("Total Calories: " + totalCalories);
            averageCaloriesLabel.setText("Avg Calories/Workout: " + decimalFormat.format(avgCalories));
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    // Refresh both the table and summary statistics.
    private void refreshWorkoutView() {
        loadWorkoutTable();
        loadSummaryStats();
    }

    // Delete the selected workout after confirmation.
    private void deleteSelectedWorkout() {
        int selectedRow = workoutTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select one workout row to delete.");
            return;
        }

        int workoutId = (int) tableModel.getValueAt(selectedRow, 0);
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete workout ID " + workoutId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            workoutDAO.deleteWorkoutById(workoutId);
            refreshWorkoutView();
            JOptionPane.showMessageDialog(this, "Workout deleted.");
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    // Standard input styling for text fields.
    private void styleInput(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(220, 30));
    }

    // Primary button styling used for main actions.
    private void stylePrimaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(new Color(0, 120, 212));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // Styling for destructive action buttons.
    private void styleDangerButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(new Color(204, 52, 52));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // Styling for summary statistic labels.
    private void styleStatLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setOpaque(true);
        label.setBackground(new Color(235, 245, 255));
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 220, 240)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
    }

    // Centralized database error dialog.
    private void showDbError(Exception ex) {
        JOptionPane.showMessageDialog(this,
                "Database error: " + ex.getMessage() + "\nCheck MySQL settings in DBConnection.java");
    }
}
