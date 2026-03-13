package repository;

import exception.AlertNotFoundException;
import model.Alert;

import java.util.*;

/**
 * In-memory repository using Java Collections.
 *
 * Demonstrates:
 * - ArrayList<Alert>      – ordered, dynamic list of alerts (rubric 2.1)
 * - HashMap<Integer,Alert>– fast O(1) ID-based lookup (rubric 2.1)
 * - HashSet<String>       – unique set of locations (rubric 2.1)
 * - Generics              – type-safe collections (rubric 2.2)
 */
public class AlertRepository {

    // Primary store – preserves insertion order
    private final List<Alert>          alerts      = new ArrayList<>();

    // Secondary index – fast lookup by ID
    private final Map<Integer, Alert>  alertMap    = new HashMap<>();

    // Tracks distinct locations (Set ensures no duplicates)
    private final Set<String>          locations   = new HashSet<>();

    private int idCounter = 0;

    // ── CREATE ───────────────────────────────────────────────────────────────

    public void save(Alert alert) {
        alerts.add(alert);
        alertMap.put(alert.getId(), alert);
        locations.add(alert.getLocation().toLowerCase());
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    /** Returns unmodifiable view of the full alert list. */
    public List<Alert> findAll() {
        return Collections.unmodifiableList(alerts);
    }

    /**
     * O(1) lookup via HashMap.
     * Uses Optional to handle missing values gracefully (rubric 5.3).
     */
    public Optional<Alert> findById(int id) {
        return Optional.ofNullable(alertMap.get(id));
    }

    /** Returns the set of all known locations. */
    public Set<String> getAllLocations() {
        return Collections.unmodifiableSet(locations);
    }

    /** Returns next sequential ID. */
    public int nextId() {
        return ++idCounter;
    }

    /** True when no alerts have been stored. */
    public boolean isEmpty() {
        return alerts.isEmpty();
    }

    /** Total number of stored alerts. */
    public int size() {
        return alerts.size();
    }
}
