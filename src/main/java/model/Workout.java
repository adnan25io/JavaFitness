package model;

// Represents a workout performed by a member.
public class Workout {
    // Unique identifier for the workout.
    private int id;
    // Foreign key to the member who performed the workout.
    private int memberId;
    // Workout type (e.g., Cardio, Strength).
    private String type;
    // Duration in minutes.
    private int duration;
    // Calories burned during the workout.
    private int calories;

    // No-arg constructor for frameworks/serialization.
    public Workout() {
    }

    // Full constructor for initializing all fields.
    public Workout(int id, int memberId, String type, int duration, int calories) {
        this.id = id;
        this.memberId = memberId;
        this.type = type;
        this.duration = duration;
        this.calories = calories;
    }

    // Constructor used when id is assigned later (e.g., by a database).
    public Workout(int memberId, String type, int duration, int calories) {
        this.memberId = memberId;
        this.type = type;
        this.duration = duration;
        this.calories = calories;
    }

    // Returns the workout id.
    public int getId() {
        return id;
    }

    // Sets the workout id.
    public void setId(int id) {
        this.id = id;
    }

    // Returns the associated member id.
    public int getMemberId() {
        return memberId;
    }

    // Sets the associated member id.
    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    // Returns the workout type.
    public String getType() {
        return type;
    }

    // Sets the workout type.
    public void setType(String type) {
        this.type = type;
    }

    // Returns the workout duration in minutes.
    public int getDuration() {
        return duration;
    }

    // Sets the workout duration in minutes.
    public void setDuration(int duration) {
        this.duration = duration;
    }

    // Returns calories burned.
    public int getCalories() {
        return calories;
    }

    // Sets calories burned.
    public void setCalories(int calories) {
        this.calories = calories;
    }
}
