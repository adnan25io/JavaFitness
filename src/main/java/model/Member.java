package model;

// Represents a member with basic profile fields.
public class Member {
    // Unique identifier for the member.
    private int id;
    // Display name for the member.
    private String name;
    // Age of the member.
    private int age;
    // Goal or objective associated with the member.
    private String goal;

    // No-arg constructor for frameworks/serialization.
    public Member() {
    }

    // Full constructor for initializing all fields.
    public Member(int id, String name, int age, String goal) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.goal = goal;
    }

    // Constructor used when id is assigned later (e.g., by a database).
    public Member(String name, int age, String goal) {
        this.name = name;
        this.age = age;
        this.goal = goal;
    }

    // Returns the member id.
    public int getId() {
        return id;
    }

    // Sets the member id.
    public void setId(int id) {
        this.id = id;
    }

    // Returns the member name.
    public String getName() {
        return name;
    }

    // Sets the member name.
    public void setName(String name) {
        this.name = name;
    }

    // Returns the member age.
    public int getAge() {
        return age;
    }

    // Sets the member age.
    public void setAge(int age) {
        this.age = age;
    }

    // Returns the member goal.
    public String getGoal() {
        return goal;
    }

    // Sets the member goal.
    public void setGoal(String goal) {
        this.goal = goal;
    }

    @Override
    // Provides a compact display string for the member.
    public String toString() {
        return name + " (ID: " + id + ")";
    }
}
