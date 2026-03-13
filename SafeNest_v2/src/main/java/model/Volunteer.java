package model;

/**
 * Represents a volunteer who responds to safety alerts.
 * Demonstrates: inheritance, super, constructor overloading, this().
 */
public class Volunteer extends Person {

    private String location;

    public Volunteer(String id, String name, String location) {
        super(id, name);
        this.location = location;
    }

    public Volunteer(String id, String name) {
        this(id, name, "Unknown");
    }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    @Override
    public String role() { return "Volunteer"; }

    @Override
    public String toString() {
        return super.toString() + " [area=" + location + "]";
    }
}
