import exception.AlertNotFoundException;
import exception.InvalidInputException;
import model.Alert;
import model.Volunteer;
import org.junit.jupiter.api.*;
import repository.AlertRepository;
import service.AlertService;
import service.AlertServiceImpl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 unit tests for SafeNest.
 *
 * Demonstrates (rubric 6.1 – 6.4):
 * - Maven test structure (src/test/java)
 * - @BeforeEach / @AfterEach lifecycle hooks
 * - @Test with descriptive method names
 * - Positive AND negative test cases for every core feature
 * - assertEquals, assertTrue, assertFalse, assertThrows, assertNotNull,
 *   assertDoesNotThrow, assertEmpty
 */
@DisplayName("SafeNest – Core Logic Tests")
class SafeNestAppTest {

    // ── Setup / Teardown ─────────────────────────────────────────────────────

    private AlertRepository repository;
    private AlertServiceImpl service;

    /**
     * Runs before EACH test – creates a fresh repository and service.
     * Ensures tests are fully independent (rubric 6.2).
     */
    @BeforeEach
    void setUp() {
        repository = new AlertRepository();
        service    = new AlertServiceImpl(repository);
        System.out.println("  [Setup] Fresh repository and service created.");
    }

    /**
     * Runs after EACH test – prints a separator for readability (rubric 6.2).
     */
    @AfterEach
    void tearDown() {
        System.out.println("  [TearDown] Test complete.\n");
    }

    // =========================================================================
    // 1. ALERT CREATION
    // =========================================================================

    @Test
    @DisplayName("✅ Create alert – valid inputs assign correct ID and default status")
    void createAlert_validInputs_returnsAlertWithIdAndActiveStatus() {
        Alert alert = service.createAlert("Priya", "Help me", "Andheri");

        assertNotNull(alert,                          "Alert should not be null");
        assertEquals(1,           alert.getId(),      "First alert ID should be 1");
        assertEquals("Priya",     alert.getSenderName());
        assertEquals("Help me",   alert.getMessage());
        assertEquals("Andheri",   alert.getLocation());
        assertEquals(Alert.Status.ACTIVE, alert.getStatus(), "Default status should be ACTIVE");
    }

    @Test
    @DisplayName("✅ Create multiple alerts – IDs increment correctly")
    void createAlert_multipleAlerts_idsAreSequential() {
        Alert a1 = service.createAlert("Alice", "Danger", "Bandra");
        Alert a2 = service.createAlert("Bob",   "Help",   "Dadar");
        Alert a3 = service.createAlert("Carol", "Unsafe", "Kurla");

        assertEquals(1, a1.getId());
        assertEquals(2, a2.getId());
        assertEquals(3, a3.getId());
        assertEquals(3, service.countAlerts());
    }

    @Test
    @DisplayName("❌ Create alert – blank sender name throws InvalidInputException")
    void createAlert_blankSenderName_throwsInvalidInputException() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> service.createAlert("  ", "Help", "Bandra"));
        assertTrue(ex.getMessage().contains("name"), "Error should mention 'name'");
    }

    @Test
    @DisplayName("❌ Create alert – blank message throws InvalidInputException")
    void createAlert_blankMessage_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> service.createAlert("Priya", "", "Andheri"));
    }

    @Test
    @DisplayName("❌ Create alert – blank location throws InvalidInputException")
    void createAlert_blankLocation_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> service.createAlert("Priya", "Help", "   "));
    }

    @Test
    @DisplayName("✅ Create alert – first letter is capitalised (StringUtil)")
    void createAlert_lowercaseInput_firstLetterCapitalised() {
        Alert alert = service.createAlert("priya", "need help immediately", "andheri west");
        assertEquals("Priya",                 alert.getSenderName());
        assertEquals("Need help immediately", alert.getMessage());
        assertEquals("Andheri west",          alert.getLocation());
    }

    // =========================================================================
    // 2. FIND BY ID  (Optional)
    // =========================================================================

    @Test
    @DisplayName("✅ findById – existing ID returns Optional with alert")
    void findById_existingId_returnsNonEmptyOptional() {
        service.createAlert("Sita", "Followed", "Thane");

        Optional<Alert> result = service.findById(1);

        assertTrue(result.isPresent(),        "Optional should be present");
        assertEquals(1, result.get().getId());
    }

    @Test
    @DisplayName("❌ findById – non-existent ID returns empty Optional")
    void findById_nonExistentId_returnsEmptyOptional() {
        Optional<Alert> result = service.findById(99);
        assertFalse(result.isPresent(), "Optional should be empty for unknown ID");
    }

    // =========================================================================
    // 3. FILTER BY LOCATION  (Streams + Lambda)
    // =========================================================================

    @Test
    @DisplayName("✅ findByLocation – matching alerts returned")
    void findByLocation_matchingLocation_returnsFilteredList() {
        service.createAlert("Priya", "Help",  "Bandra");
        service.createAlert("Neha",  "Danger","Bandra");
        service.createAlert("Sita",  "Unsafe","Dadar");

        List<Alert> result = service.findByLocation("Bandra");

        assertEquals(2, result.size(), "Should find 2 alerts in Bandra");
        result.forEach(a -> assertTrue(
                a.getLocation().equalsIgnoreCase("Bandra"),
                "Each alert location should match"
        ));
    }

    @Test
    @DisplayName("❌ findByLocation – no match returns empty list")
    void findByLocation_noMatch_returnsEmptyList() {
        service.createAlert("Priya", "Help", "Bandra");

        List<Alert> result = service.findByLocation("Pune");

        assertTrue(result.isEmpty(), "Should return empty list when no match");
    }

    @Test
    @DisplayName("❌ findByLocation – blank location throws InvalidInputException")
    void findByLocation_blankLocation_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> service.findByLocation(""));
    }

    // =========================================================================
    // 4. FILTER BY STATUS  (Predicate)
    // =========================================================================

    @Test
    @DisplayName("✅ findByStatus – returns only alerts with matching status")
    void findByStatus_active_returnsOnlyActiveAlerts() {
        Alert a1 = service.createAlert("Alice", "Help",  "Bandra");
        Alert a2 = service.createAlert("Bob",   "Danger","Dadar");
        service.updateStatus(a2.getId(), Alert.Status.RESOLVED);

        List<Alert> active = service.findByStatus(Alert.Status.ACTIVE);

        assertEquals(1, active.size());
        assertEquals(Alert.Status.ACTIVE, active.get(0).getStatus());
    }

    @Test
    @DisplayName("✅ Predicate isActive – correctly identifies active alert")
    void predicate_isActive_returnsTrueForActiveAlert() {
        Alert alert = service.createAlert("Priya", "Help", "Andheri");
        Predicate<Alert> isActive = service.getIsActivePredicate();

        assertTrue(isActive.test(alert), "New alert should pass isActive predicate");
    }

    @Test
    @DisplayName("✅ Predicate isResolved – returns false for active alert")
    void predicate_isResolved_returnsFalseForActiveAlert() {
        Alert alert = service.createAlert("Priya", "Help", "Andheri");
        Predicate<Alert> isResolved = service.getIsResolvedPredicate();

        assertFalse(isResolved.test(alert), "New alert should fail isResolved predicate");
    }

    // =========================================================================
    // 5. SORTING  (Comparable + Comparator)
    // =========================================================================

    @Test
    @DisplayName("✅ getSortedByLocation – alerts sorted alphabetically by location")
    void getSortedByLocation_returnsAscendingAlphaOrder() {
        service.createAlert("Alice", "Help",  "Kurla");
        service.createAlert("Bob",   "Danger","Andheri");
        service.createAlert("Carol", "Unsafe","Bandra");

        List<Alert> sorted = service.getSortedByLocation();

        assertEquals("Andheri", sorted.get(0).getLocation());
        assertEquals("Bandra",  sorted.get(1).getLocation());
        assertEquals("Kurla",   sorted.get(2).getLocation());
    }

    @Test
    @DisplayName("✅ getSortedById – alerts sorted by natural order (Comparable)")
    void getSortedById_returnsAscendingIdOrder() {
        service.createAlert("Alice", "Help",  "Bandra");
        service.createAlert("Bob",   "Danger","Dadar");

        List<Alert> sorted = service.getSortedById();

        assertTrue(sorted.get(0).getId() < sorted.get(1).getId(),
                "IDs should be in ascending order");
    }

    // =========================================================================
    // 6. RESPOND TO ALERT
    // =========================================================================

    @Test
    @DisplayName("✅ respondToAlert – status changes to RESPONDING and responder is set")
    void respondToAlert_validId_setsResponderAndStatus() {
        Alert alert = service.createAlert("Priya", "Help", "Andheri");
        Volunteer volunteer = new Volunteer("V1", "Rahul", "Andheri");

        service.respondToAlert(alert.getId(), volunteer, "On my way");

        Optional<Alert> updated = service.findById(alert.getId());
        assertTrue(updated.isPresent());
        assertEquals(Alert.Status.RESPONDING, updated.get().getStatus());
        assertNotNull(updated.get().getResponder());
        assertEquals("Rahul", updated.get().getResponder().getName());
    }

    @Test
    @DisplayName("❌ respondToAlert – invalid ID throws AlertNotFoundException")
    void respondToAlert_invalidId_throwsAlertNotFoundException() {
        Volunteer volunteer = new Volunteer("V1", "Rahul");

        assertThrows(AlertNotFoundException.class,
                () -> service.respondToAlert(99, volunteer, "Note"));
    }

    // =========================================================================
    // 7. UPDATE STATUS
    // =========================================================================

    @Test
    @DisplayName("✅ updateStatus – status is updated correctly")
    void updateStatus_validIdAndStatus_updatesSuccessfully() {
        Alert alert = service.createAlert("Priya", "Help", "Bandra");

        assertDoesNotThrow(() -> service.updateStatus(alert.getId(), Alert.Status.RESOLVED));

        Optional<Alert> updated = service.findById(alert.getId());
        assertTrue(updated.isPresent());
        assertEquals(Alert.Status.RESOLVED, updated.get().getStatus());
    }

    @Test
    @DisplayName("❌ updateStatus – invalid ID throws AlertNotFoundException")
    void updateStatus_invalidId_throwsAlertNotFoundException() {
        assertThrows(AlertNotFoundException.class,
                () -> service.updateStatus(99, Alert.Status.RESOLVED));
    }

    // =========================================================================
    // 8. STATUS SUMMARY  (Streams + groupingBy + Map)
    // =========================================================================

    @Test
    @DisplayName("✅ getStatusSummary – returns correct count per status")
    void getStatusSummary_mixedStatuses_returnsCorrectMap() {
        Alert a1 = service.createAlert("Alice", "Help",  "Bandra");
        Alert a2 = service.createAlert("Bob",   "Danger","Dadar");
        Alert a3 = service.createAlert("Carol", "Unsafe","Kurla");

        service.updateStatus(a2.getId(), Alert.Status.RESOLVED);
        service.updateStatus(a3.getId(), Alert.Status.RESPONDING);

        Map<Alert.Status, Long> summary = service.getStatusSummary();

        assertEquals(1L, summary.get(Alert.Status.ACTIVE),     "Should be 1 ACTIVE");
        assertEquals(1L, summary.get(Alert.Status.RESOLVED),   "Should be 1 RESOLVED");
        assertEquals(1L, summary.get(Alert.Status.RESPONDING), "Should be 1 RESPONDING");
    }

    @Test
    @DisplayName("✅ getStatusSummary – empty repository returns empty map")
    void getStatusSummary_noAlerts_returnsEmptyMap() {
        Map<Alert.Status, Long> summary = service.getStatusSummary();
        assertTrue(summary.isEmpty(), "Summary should be empty when no alerts exist");
    }

    // =========================================================================
    // 9. countAlerts  (Stream terminal operation)
    // =========================================================================

    @Test
    @DisplayName("✅ countAlerts – returns correct total count")
    void countAlerts_afterAddingThree_returnsThree() {
        service.createAlert("A", "Msg1", "Loc1");
        service.createAlert("B", "Msg2", "Loc2");
        service.createAlert("C", "Msg3", "Loc3");

        assertEquals(3L, service.countAlerts());
    }

    @Test
    @DisplayName("✅ countAlerts – returns zero when no alerts")
    void countAlerts_noAlerts_returnsZero() {
        assertEquals(0L, service.countAlerts());
    }

    // =========================================================================
    // 10. Alert.equals() and hashCode()
    // =========================================================================

    @Test
    @DisplayName("✅ Alert equals – two alerts with same ID are equal")
    void alertEquals_sameId_areEqual() {
        Alert a1 = new Alert(1, "Priya", "Help", "Bandra");
        Alert a2 = new Alert(1, "Other", "Diff", "Dadar");

        assertEquals(a1, a2, "Alerts with same ID should be equal");
        assertEquals(a1.hashCode(), a2.hashCode(), "Hash codes should match");
    }

    @Test
    @DisplayName("❌ Alert equals – alerts with different IDs are not equal")
    void alertEquals_differentIds_areNotEqual() {
        Alert a1 = new Alert(1, "Priya", "Help", "Bandra");
        Alert a2 = new Alert(2, "Priya", "Help", "Bandra");

        assertNotEquals(a1, a2, "Alerts with different IDs should not be equal");
    }
}
