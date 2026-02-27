package dao;

import model.Workout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Data access object for CRUD and reporting on workouts.
public class WorkoutDAO {

    // Insert a new workout row.
    public void addWorkout(Workout workout) throws SQLException {
        String sql = "INSERT INTO workouts(member_id, type, duration, calories) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, workout.getMemberId());
            statement.setString(2, workout.getType());
            statement.setInt(3, workout.getDuration());
            statement.setInt(4, workout.getCalories());
            statement.executeUpdate();
        }
    }

    // Retrieve all workouts with member names for the table view.
    public List<Object[]> getAllWorkoutRows() throws SQLException {
        String sql = """
                SELECT w.id, m.name AS member_name, w.type, w.duration, w.calories
                FROM workouts w
                JOIN members m ON w.member_id = m.id
                ORDER BY w.id DESC
                """;
        List<Object[]> rows = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Object[] row = new Object[]{
                        resultSet.getInt("id"),
                        resultSet.getString("member_name"),
                        resultSet.getString("type"),
                        resultSet.getInt("duration"),
                        resultSet.getInt("calories")
                };
                rows.add(row);
            }
        }

        return rows;
    }

    // Retrieve workouts for a single member for the table view.
    public List<Object[]> getWorkoutRowsByMember(int memberId) throws SQLException {
        String sql = """
                SELECT w.id, m.name AS member_name, w.type, w.duration, w.calories
                FROM workouts w
                JOIN members m ON w.member_id = m.id
                WHERE m.id = ?
                ORDER BY w.id DESC
                """;
        List<Object[]> rows = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, memberId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Object[] row = new Object[]{
                            resultSet.getInt("id"),
                            resultSet.getString("member_name"),
                            resultSet.getString("type"),
                            resultSet.getInt("duration"),
                            resultSet.getInt("calories")
                    };
                    rows.add(row);
                }
            }
        }

        return rows;
    }

    // Delete a workout by primary key.
    public void deleteWorkoutById(int workoutId) throws SQLException {
        String sql = "DELETE FROM workouts WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, workoutId);
            statement.executeUpdate();
        }
    }

    // Aggregate total calories burned across all workouts.
    public int getTotalCalories() throws SQLException {
        String sql = "SELECT COALESCE(SUM(calories), 0) AS total_calories FROM workouts";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt("total_calories");
            }
        }

        return 0;
    }

    // Count total number of workouts.
    public int getTotalWorkouts() throws SQLException {
        String sql = "SELECT COUNT(*) AS total_workouts FROM workouts";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("total_workouts");
            }
        }

        return 0;
    }

    // Compute average calories burned per workout.
    public double getAverageCalories() throws SQLException {
        String sql = "SELECT COALESCE(AVG(calories), 0) AS avg_calories FROM workouts";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getDouble("avg_calories");
            }
        }

        return 0;
    }
}
