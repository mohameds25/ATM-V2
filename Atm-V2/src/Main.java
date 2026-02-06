import entities.ATM;
import entities.User;
import repositories.json.JsonATMRepository;
import repositories.json.JsonTransactionRepository;
import repositories.json.JsonUserRepository;
import services.ATMService;
import services.AuthenticationService;
import services.TechnicianService;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // ================= REPOSITORIES =================
        JsonATMRepository atmRepository = new JsonATMRepository();
        JsonUserRepository userRepository = new JsonUserRepository();
        JsonTransactionRepository transactionRepository = new JsonTransactionRepository();

        // ================= LOAD ATM =================
        ATM atm = atmRepository.loadATM();

        // ================= SERVICES =================
        ATMService atmService =
                new ATMService(atm, atmRepository, userRepository, transactionRepository);

        AuthenticationService authService =
                new AuthenticationService(userRepository);

        TechnicianService technicianService =
                new TechnicianService(atm, atmRepository, userRepository);

        // ================= MAIN LOOP =================
        while (true) {
            System.out.println("\n===== ATM SYSTEM =====");
            System.out.println("1. User Login");
            System.out.println("2. Technician Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1" -> {
                    User user = authService.authenticate(scanner);
                    if (user != null) {
                        userMenu(user, atmService);
                    }
                }

                case "2" -> {
                    if (technicianService.login(scanner)) {
                        technicianMenu(technicianService);
                    }
                }

                case "3" -> {
                    System.out.println("👋 Goodbye!");
                    return;
                }

                default -> System.out.println("❌ Invalid option");
            }
        }
    }

    // ================= USER MENU =================
    private static void userMenu(User user, ATMService atmService) {

        while (true) {
            System.out.println("\n===== USER MENU =====");
            System.out.println("1. Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. View Transactions");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1" ->
                        System.out.println("💰 Balance: " + user.getBalance());

                case "2" -> {
                    System.out.print("Amount: ");
                    double amount = readDouble();
                    boolean receipt = askReceipt();
                    atmService.deposit(user, amount, receipt);
                }

                case "3" -> {
                    System.out.print("Amount: ");
                    double amount = readDouble();
                    boolean receipt = askReceipt();
                    atmService.withdraw(user, amount, receipt);
                }

                case "4" -> {
                    System.out.print("Receiver username: ");
                    String receiver = scanner.nextLine();
                    System.out.print("Amount: ");
                    double amount = readDouble();
                    atmService.transfer(user, receiver, amount);
                }

                case "5" -> {
                    atmService.showTransactions(user);
                }

                case "6" -> {
                    System.out.println("↩ Returning to ATM menu");
                    return;
                }

                default -> System.out.println("❌ Invalid option");
            }
        }
    }

    // ================= TECHNICIAN MENU =================
    private static void technicianMenu(TechnicianService tech) {

        while (true) {
            System.out.println("\n===== TECHNICIAN MENU =====");
            System.out.println("1. View ATM Status");
            System.out.println("2. Refill Cash");
            System.out.println("3. Refill Receipt Paper");
            System.out.println("4. Refill Ink");
            System.out.println("5. Reset User Attempts");
            System.out.println("6. Upgrade Hardware");
            System.out.println("7. Upgrade Firmware");
            System.out.println("8. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1" -> tech.viewATMStatus();

                case "2" -> {
                    System.out.print("Denomination: ");
                    int denom = Integer.parseInt(scanner.nextLine());
                    System.out.print("Quantity: ");
                    int qty = Integer.parseInt(scanner.nextLine());
                    tech.refillCash(denom, qty);
                }

                case "3" -> {
                    System.out.print("Amount: ");
                    tech.refillPaper(Integer.parseInt(scanner.nextLine()));
                }

                case "4" -> {
                    System.out.print("Amount: ");
                    tech.refillInk(Integer.parseInt(scanner.nextLine()));
                }

                case "5" -> {
                    System.out.print("Username: ");
                    tech.resetUserAttempts(scanner.nextLine());
                }

                case "6" -> tech.upgradeHardware();
                case "7" -> tech.upgradeFirmware();

                case "8" -> {
                    System.out.println("↩ Returning to ATM menu");
                    return;
                }

                default -> System.out.println("❌ Invalid option");
            }
        }
    }

    // ================= HELPERS =================
    private static double readDouble() {
        double value = Double.parseDouble(scanner.nextLine());
        return value;
    }

    private static boolean askReceipt() {
        System.out.print("Print receipt? (true/false): ");
        return Boolean.parseBoolean(scanner.nextLine());
    }
}
