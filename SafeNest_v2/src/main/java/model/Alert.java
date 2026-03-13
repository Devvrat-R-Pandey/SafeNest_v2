package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Represents a safety alert raised by an AlertSender.
 *
 * Demonstrates:
 * - Encapsulation (private fields + getters/setters)
 * - Comparable: natural ordering by ID (rubric 3.1)
 * - equals() and hashCode() override (rubric 3.2)
 * - Enum for type-safe status values
 */
public class Alert implements Comparable<Alert> {

    // ── Status enum ─────────────────────────────────────────────────────────
    public enum Status {
        ACTIVE, RESPONDING, RESOLVED, DISMISSED
    }

    // ── Fields ───────────────────────────────────────────────────────────────
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final int           id;
    private       String        senderName;   // name of the woman who raised it
    private       String        message;
    private       String        location;
    private       Status        status;
    private final LocalDateTime raisedAt;
    private       Volunteer     responder;
    private       String        responseNote;

    // ── Constructor ──────────────────────────────────────────────────────────
    public Alert(int id, String senderName, String message, String location) {
        this.id         = id;
        this.senderName = senderName;
        this.message    = message;
        this.location   = location;
        this.status     = Status.ACTIVE;
        this.raisedAt   = LocalDateTime.now();
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int           getId()           { return id; }
    public String        getSenderName()   { return senderName; }
    public String        getMessage()      { return message; }
    public String        getLocation()     { return location; }
    public Status        getStatus()       { return status; }
    public LocalDateTime getRaisedAt()     { return raisedAt; }
    public Volunteer     getResponder()    { return responder; }
    public String        getResponseNote() { return responseNote; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setSenderName(String senderName)   { this.senderName = senderName; }
    public void setMessage(String message)         { this.message = message; }
    public void setLocation(String location)       { this.location = location; }
    public void setStatus(Status status)           { this.status = status; }
    public void setResponder(Volunteer responder)  { this.responder = responder; }
    public void setResponseNote(String note)       { this.responseNote = note; }

    // ── Comparable: natural order = ascending ID ─────────────────────────────
    @Override
    public int compareTo(Alert other) {
        return Integer.compare(this.id, other.id);
    }

    // ── equals / hashCode based on unique ID (rubric 3.2) ───────────────────
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Alert)) return false;
        Alert alert = (Alert) o;
        return id == alert.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // ── Display ──────────────────────────────────────────────────────────────
    public void display() {
        System.out.println("--------------------------------------------------");
        System.out.printf ("Alert ID   : %d%n",   id);
        System.out.printf ("Sender     : %s%n",   senderName);
        System.out.printf ("Message    : %s%n",   message);
        System.out.printf ("Location   : %s%n",   location);
        System.out.printf ("Status     : %s%n",   status);
        System.out.printf ("Raised At  : %s%n",   raisedAt.format(FMT));
        if (responder != null)
            System.out.printf("Responder  : %s (ID: %s)%n",
                    responder.getName(), responder.getId());
        if (responseNote != null && !responseNote.isBlank())
            System.out.printf("Note       : %s%n", responseNote);
        System.out.println("--------------------------------------------------");
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s | %s",
                id, senderName, message, location, status);
    }
}
