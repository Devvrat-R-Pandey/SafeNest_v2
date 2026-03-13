package model;

/**
 * Represents a woman raising a safety alert.
 * Demonstrates: inheritance, super, constructor overloading, this().
 */
public class AlertSender extends Person {

    private String phoneNumber;

    public AlertSender(String id, String name, String phoneNumber) {
        super(id, name);
        this.phoneNumber = phoneNumber;
    }

    public AlertSender(String id, String name) {
        this(id, name, "N/A");
    }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @Override
    public String role() { return "AlertSender"; }

    @Override
    public String toString() {
        return super.toString() + " [phone=" + phoneNumber + "]";
    }
}
