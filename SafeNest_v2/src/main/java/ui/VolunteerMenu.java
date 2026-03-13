package ui;

import exception.AlertNotFoundException;
import exception.InvalidInputException;
import model.Alert;
import model.Volunteer;
import service.AlertService;
import util.StringUtil;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * Console menu for the Volunteer role.
 * Demonstrates: Scanner, loops, switch-case, Optional, Stream results display,
 *               try-catch-finally, Consumer lambda via forEach (rubric 4.1).
 */
public class VolunteerMenu {

    private final AlertService alertService;
    private final Scanner      scanner;

    public VolunteerMenu(AlertService alertService, Scanner scanner) {
        this.alertService = alertService;
        this.scanner      = scanner;
    }

    public void show() {
        System.out.println("\n--- Volunteer Login ---");
        String id   = readNonBlank("Volunteer ID  : ");
        String name = readNonBlank("Volunteer Name: ");

        Volunteer volunteer = new Volunteer(id, name);
        System.out.println("  Welcome, " + volunteer.getName() + "!");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> viewAllAlerts();
                case "2" -> filterByLocation();
                case "3" -> respondToAlert(volunteer);
                case "4" -> updateAlertStatus();
                case "5" -> viewStatusSummary();
                case "0" -> running = false;
                default  -> System.out.println("  Invalid option. Please enter 1-5 or 0.");
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("====  Volunteer Menu  ====");
        System.out.println("1. View all alerts");
        System.out.println("2. Filter alerts by location");
        System.out.println("3. Respond to an alert");
        System.out.println("4. Update alert status");
        System.out.println("5. View status summary");
        System.out.println("0. Back to main menu");
        System.out.print("Choose: ");
    }

    // ── 1. View all alerts ────────────────────────────────────────────────────

    private void viewAllAlerts() {
        System.out.println("\n--- All Alerts ---");
        List<Alert> alerts = alertService.getAllAlerts();

        if (alerts.isEmpty()) {
            System.out.println("  No alerts found.");
            return;
        }

        System.out.printf("%-4s | %-15s | %-20s | %s%n", "ID", "Sender", "Location", "Status");
        System.out.println("-".repeat(65));

        // Consumer lambda via forEach (rubric 4.1)
        alerts.forEach(a ->
                System.out.println(StringUtil.formatRow(
                        a.getId(), a.getSenderName(), a.getLocation(), a.getStatus().name()))
        );

        System.out.println("-".repeat(65));
        System.out.println("  Total: " + alertService.countAlerts() + " alert(s)");
    }

    // ── 2. Filter by location ─────────────────────────────────────────────────

    private void filterByLocation() {
        System.out.println("\n--- Filter Alerts by Location ---");
        try {
            String location = readNonBlank("Enter location to search: ");
            List<Alert> filtered = alertService.findByLocation(location);

            if (filtered.isEmpty()) {
                System.out.println("  No alerts found for location: " + location);
                return;
            }

            System.out.println("  Found " + filtered.size() + " alert(s) in '" + location + "':");
            filtered.forEach(Alert::display);   // method reference as Consumer (rubric 4.1)

        } catch (InvalidInputException e) {
            System.out.println("  Input error: " + e.getMessage());
        }
    }

    // ── 3. Respond to alert ───────────────────────────────────────────────────

    private void respondToAlert(Volunteer volunteer) {
        System.out.println("\n--- Respond to Alert ---");
        try {
            int    id   = readAlertId("Enter Alert ID to respond to: ");
            String note = readNonBlank("Enter your response note     : ");

            alertService.respondToAlert(id, volunteer, note);

            // Optional usage – display after update (rubric 5.3)
            Optional<Alert> updated = alertService.findById(id);
            updated.ifPresent(a -> {
                System.out.println("  ✅ You are now responding to Alert #" + id);
                a.display();
            });

        } catch (AlertNotFoundException e) {
            System.out.println("  Error: " + e.getMessage());
        } catch (InvalidInputException e) {
            System.out.println("  Input error: " + e.getMessage());
        }
    }

    // ── 4. Update status ──────────────────────────────────────────────────────

    private void updateAlertStatus() {
        System.out.println("\n--- Update Alert Status ---");
        try {
            int id = readAlertId("Enter Alert ID to update: ");

            // Optional.ifPresentOrElse – show current status or error (rubric 5.3)
            Optional<Alert> found = alertService.findById(id);
            found.ifPresentOrElse(
                    a -> System.out.println("  Current status: " + a.getStatus()),
                    ()  -> { throw new AlertNotFoundException(id); }
            );

            printStatusMenu();
            String choice = scanner.nextLine().trim();

            Alert.Status newStatus = switch (choice) {
                case "1" -> Alert.Status.ACTIVE;
                case "2" -> Alert.Status.RESPONDING;
                case "3" -> Alert.Status.RESOLVED;
                case "4" -> Alert.Status.DISMISSED;
                default  -> null;
            };

            if (newStatus == null) {
                System.out.println("  Invalid choice. Update cancelled.");
                return;
            }

            alertService.updateStatus(id, newStatus);
            System.out.println("  ✅ Alert #" + id + " status updated to: " + newStatus);

        } catch (AlertNotFoundException e) {
            System.out.println("  Error: " + e.getMessage());
        } catch (InvalidInputException e) {
            System.out.println("  Input error: " + e.getMessage());
        } finally {
            System.out.println("  Update operation complete.");   // finally always runs
        }
    }

    private void printStatusMenu() {
        System.out.println("  Select new status:");
        System.out.println("  1. ACTIVE");
        System.out.println("  2. RESPONDING");
        System.out.println("  3. RESOLVED");
        System.out.println("  4. DISMISSED");
        System.out.print("  Choose: ");
    }

    // ── 5. Status summary ─────────────────────────────────────────────────────

    /**
     * Displays the Map<Status, Long> produced by groupingBy stream (rubric 4.4).
     * forEach on Map uses BiConsumer lambda (rubric 4.1).
     */
    private void viewStatusSummary() {
        System.out.println("\n--- Alert Status Summary ---");
        Map<Alert.Status, Long> summary = alertService.getStatusSummary();

        if (summary.isEmpty()) {
            System.out.println("  No alerts yet.");
            return;
        }

        summary.forEach((status, count) ->
                System.out.printf("  %-12s : %d%n", status, count)
        );
        System.out.println("  Total: " + alertService.countAlerts());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private int readAlertId(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int id = Integer.parseInt(scanner.nextLine().trim());
                if (id <= 0) System.out.println("  ID must be positive. Try again.");
                else return id;
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a numeric Alert ID.");
            }
        }
    }

    private String readNonBlank(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine();
            if (StringUtil.isBlank(input))
                System.out.println("  This field cannot be blank. Please try again.");
        } while (StringUtil.isBlank(input));
        return input.trim();
    }
}
