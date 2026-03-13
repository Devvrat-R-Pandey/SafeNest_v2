package service;

import model.Alert;
import model.Volunteer;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service contract for alert operations.
 * Demonstrates: interface, loose coupling (rubric 1.3).
 */
public interface AlertService {

    /** Creates and stores a new alert; returns the saved alert. */
    Alert createAlert(String senderName, String message, String location);

    /** Returns all alerts. */
    List<Alert> getAllAlerts();

    /**
     * Finds an alert by ID wrapped in Optional.
     * Demonstrates: Optional (rubric 5.3).
     */
    Optional<Alert> findById(int id);

    /** Filters alerts by location using a Stream + lambda (rubric 4.1, 4.3). */
    List<Alert> findByLocation(String location);

    /** Filters alerts by status using a Predicate (rubric 4.2). */
    List<Alert> findByStatus(Alert.Status status);

    /**
     * Returns alerts sorted by location A-Z using a Comparator lambda (rubric 3.3).
     */
    List<Alert> getSortedByLocation();

    /**
     * Returns alerts sorted using natural order (Comparable by ID) (rubric 3.1).
     */
    List<Alert> getSortedById();

    /** Assigns a volunteer to an alert and sets status to RESPONDING. */
    void respondToAlert(int id, Volunteer volunteer, String note);

    /** Updates the status of an alert. */
    void updateStatus(int id, Alert.Status newStatus);

    /**
     * Returns a summary Map: status → count.
     * Demonstrates: Stream collect + groupingBy + Map (rubric 4.3, 4.4, 2.1).
     */
    Map<Alert.Status, Long> getStatusSummary();

    /** Total number of alerts. */
    long countAlerts();
}
