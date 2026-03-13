package ui;

import exception.InvalidInputException;
import model.Alert;
import service.AlertService;
import util.StringUtil;

import java.util.Scanner;

/**
 * Console menu for the Alert Sender role.
 * Demonstrates: Scanner, loops, try-catch, do-while validation.
 */
public class AlertSenderMenu {

    private final AlertService alertService;
    private final Scanner      scanner;

    public AlertSenderMenu(AlertService alertService, Scanner scanner) {
        this.alertService = alertService;
        this.scanner      = scanner;
    }

    public void show() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> raiseAlert();
                case "0" -> running = false;
                default  -> System.out.println("  Invalid option. Please enter 1 or 0.");
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("====  Alert Sender Menu  ====");
        System.out.println("1. Raise a new alert");
        System.out.println("0. Back to main menu");
        System.out.print("Choose: ");
    }

    private void raiseAlert() {
        System.out.println("\n--- Raise Alert ---");
        try {
            String name     = readNonBlank("Your name                        : ");
            String message  = readNonBlank("Describe the situation           : ");
            String location = readNonBlank("Your current location            : ");

            Alert alert = alertService.createAlert(name, message, location);

            System.out.println("\n  ✅ Alert raised successfully!");
            System.out.println("  Your Alert ID: " + alert.getId()
                    + "  (keep this to track your alert)");
            alert.display();

        } catch (InvalidInputException e) {
            System.out.println("  Input error: " + e.getMessage());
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
