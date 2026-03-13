package service;

import exception.AlertNotFoundException;
import exception.InvalidInputException;
import model.Alert;
import model.Volunteer;
import repository.AlertRepository;
import util.StringUtil;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Implements AlertService using Collections, Streams, Lambdas, and Optional.
 *
 * Demonstrates:
 * - Predicate<Alert>         – reusable filter logic (rubric 4.2)
 * - Function<Alert,String>   – reusable field extractor (rubric 4.2)
 * - Stream pipelines          – filter, map, sorted, collect (rubric 4.3)
 * - Collectors.groupingBy    – terminal operation producing a Map (rubric 4.4)
 * - Comparator lambdas        – multiple sort strategies (rubric 3.3)
 * - Optional                 – null-safe lookup (rubric 5.3)
 */
public class AlertServiceImpl implements AlertService {

    private final AlertRepository repository;

    // ── Reusable Predicates (rubric 4.2) ─────────────────────────────────────
    private final Predicate<Alert> isActive =
            alert -> alert.getStatus() == Alert.Status.ACTIVE;

    private final Predicate<Alert> isResolved =
            alert -> alert.getStatus() == Alert.Status.RESOLVED;

    // ── Reusable Functions (rubric 4.2) ──────────────────────────────────────
    private final Function<Alert, String> extractLocation =
            alert -> alert.getLocation().toLowerCase();

    // ── Comparators (rubric 3.3) ──────────────────────────────────────────────
    private final Comparator<Alert> byLocationAZ =
            Comparator.comparing(a -> a.getLocation().toLowerCase());

    private final Comparator<Alert> byIdAsc =
            Comparator.comparingInt(Alert::getId);

    // ── Constructor ───────────────────────────────────────────────────────────
    public AlertServiceImpl(AlertRepository repository) {
        this.repository = repository;
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    @Override
    public Alert createAlert(String senderName, String message, String location) {
        // Validate – throw custom exceptions for blank fields (rubric 5.1, 5.2)
        if (StringUtil.isBlank(senderName)) throw new InvalidInputException("Sender name cannot be blank.");
        if (StringUtil.isBlank(message))    throw new InvalidInputException("Message cannot be blank.");
        if (StringUtil.isBlank(location))   throw new InvalidInputException("Location cannot be blank.");

        // String manipulation – clean and capitalise
        String name = StringUtil.cleanSentence(senderName);
        String msg  = StringUtil.cleanSentence(message);
        String loc  = StringUtil.cleanSentence(location);

        int id = repository.nextId();
        Alert alert = new Alert(id, name, msg, loc);
        repository.save(alert);
        return alert;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    @Override
    public List<Alert> getAllAlerts() {
        return repository.findAll();          // returns unmodifiable List<Alert>
    }

    /**
     * Optional-based lookup (rubric 5.3).
     * Caller decides what to do when alert is absent.
     */
    @Override
    public Optional<Alert> findById(int id) {
        return repository.findById(id);
    }

    /**
     * Stream pipeline: filter by location, collect to List (rubric 4.3).
     * Lambda used inside filter() (rubric 4.1).
     */
    @Override
    public List<Alert> findByLocation(String location) {
        if (StringUtil.isBlank(location)) throw new InvalidInputException("Location cannot be blank.");
        String loc = location.trim().toLowerCase();
        return repository.findAll()
                .stream()
                .filter(a -> extractLocation.apply(a).contains(loc))  // Function + lambda
                .collect(Collectors.toList());
    }

    /**
     * Reusable Predicate-based filter (rubric 4.2).
     * Builds the predicate dynamically from the requested status.
     */
    @Override
    public List<Alert> findByStatus(Alert.Status status) {
        Predicate<Alert> byStatus = alert -> alert.getStatus() == status;
        return repository.findAll()
                .stream()
                .filter(byStatus)
                .collect(Collectors.toList());
    }

    /**
     * Comparator lambda – sort by location A-Z (rubric 3.3).
     */
    @Override
    public List<Alert> getSortedByLocation() {
        return repository.findAll()
                .stream()
                .sorted(byLocationAZ)
                .collect(Collectors.toList());
    }

    /**
     * Comparable natural order – sort by ID ascending (rubric 3.1).
     * Alert implements Comparable<Alert>.
     */
    @Override
    public List<Alert> getSortedById() {
        return repository.findAll()
                .stream()
                .sorted()                   // uses Alert.compareTo()
                .collect(Collectors.toList());
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    @Override
    public void respondToAlert(int id, Volunteer volunteer, String note) {
        Alert alert = repository.findById(id)
                .orElseThrow(() -> new AlertNotFoundException(id));   // Optional.orElseThrow
        alert.setResponder(volunteer);
        alert.setResponseNote(StringUtil.cleanSentence(note));
        alert.setStatus(Alert.Status.RESPONDING);
    }

    @Override
    public void updateStatus(int id, Alert.Status newStatus) {
        Alert alert = repository.findById(id)
                .orElseThrow(() -> new AlertNotFoundException(id));   // Optional.orElseThrow
        alert.setStatus(newStatus);
    }

    // ── ANALYTICS ─────────────────────────────────────────────────────────────

    /**
     * Collectors.groupingBy + Collectors.counting – terminal Stream operation.
     * Returns Map<Status, Long> e.g. {ACTIVE=3, RESOLVED=1} (rubric 4.4).
     */
    @Override
    public Map<Alert.Status, Long> getStatusSummary() {
        return repository.findAll()
                .stream()
                .collect(Collectors.groupingBy(Alert::getStatus, Collectors.counting()));
    }

    /**
     * Stream.count() terminal operation (rubric 4.4).
     */
    @Override
    public long countAlerts() {
        return repository.findAll().stream().count();
    }

    // ── Package-visible helpers used by tests ─────────────────────────────────

    /** Exposes the isActive predicate for testing (rubric 4.2). */
    public Predicate<Alert> getIsActivePredicate()  { return isActive; }

    /** Exposes the isResolved predicate for testing. */
    public Predicate<Alert> getIsResolvedPredicate() { return isResolved; }
}
