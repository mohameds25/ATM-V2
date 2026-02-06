package services;

import entities.ATM;
import entities.Transaction;
import entities.TransactionType;
import entities.User;
import repositories.ATMRepository;
import repositories.TransactionRepository;
import repositories.UserRepository;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class ATMService {

    private final ATM atm;
    private final ATMRepository atmRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public ATMService(
            ATM atm,
            ATMRepository atmRepository,
            UserRepository userRepository,
            TransactionRepository transactionRepository
    ) {
        this.atm = atm;
        this.atmRepository = atmRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    // ===================== BALANCE =====================
    public void showBalance(User user) {
        System.out.println("💰 Balance: " + user.getBalance());
    }

    // ===================== DEPOSIT =====================
    public void deposit(User user, double amount, boolean wantReceipt) {

        user.setBalance(user.getBalance() + amount);
        userRepository.update(user);

        Map<Integer, Integer> depositNotes = buildDepositNotes((int) amount);
        addCashToAtm(depositNotes);

        boolean receiptPrinted = false;

        if (wantReceipt) {
            receiptPrinted = tryPrintReceipt(
                    user,
                    TransactionType.DEPOSIT,
                    (int) amount,
                    depositNotes
            );
        }

        transactionRepository.save(
                new Transaction(
                        user.getUsername(),
                        (int) amount,
                        TransactionType.DEPOSIT,
                        receiptPrinted,
                        LocalDateTime.now()
                )
        );

        atmRepository.saveATM(atm);
        System.out.println("✅ Deposit successful");
    }

    // ===================== WITHDRAW =====================
    public void withdraw(User user, double amount, boolean wantReceipt) {

        if (user.getBalance() < amount) {
            System.out.println("❌ Insufficient balance");
            return;
        }

        if (!atm.canDispense((int) amount)) {
            System.out.println("❌ ATM cannot dispense this amount");
            return;
        }

        user.setBalance(user.getBalance() - amount);
        atm.dispenseCash((int) amount);

        userRepository.update(user);

        boolean receiptPrinted = false;

        if (wantReceipt) {
            receiptPrinted = tryPrintReceipt(
                    user,
                    TransactionType.WITHDRAW,
                    (int) amount,
                    null
            );
        }

        transactionRepository.save(
                new Transaction(
                        user.getUsername(),
                        (int) amount,
                        TransactionType.WITHDRAW,
                        receiptPrinted,
                        LocalDateTime.now()
                )
        );

        atmRepository.saveATM(atm);
        System.out.println("✅ Withdrawal successful");
    }

    // ===================== TRANSFER =====================
    public void transfer(User sender, String receiverUsername, double amount) {

        User receiver = userRepository.findByUsername(receiverUsername);

        if (receiver == null) {
            System.out.println("❌ Receiver not found");
            return;
        }

        if (sender.getBalance() < amount) {
            System.out.println("❌ Insufficient balance");
            return;
        }

        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        userRepository.update(sender);
        userRepository.update(receiver);

        transactionRepository.save(
                new Transaction(
                        sender.getUsername(),
                        (int) amount,
                        TransactionType.TRANSFER,
                        false,
                        LocalDateTime.now()
                )
        );

        System.out.println("✅ Transfer successful");
    }

    // ===================== TRANSACTIONS =====================
    public void showTransactions(User user) {
        var transactions = transactionRepository.findByUsername(user.getUsername());

        System.out.println("\n===== TRANSACTIONS =====");
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction tx : transactions) {
            System.out.println(
                    tx.getTimestamp()
                            + " | " + tx.getType()
                            + " | Amount: " + tx.getAmount()
                            + " | Receipt: " + tx.isReceiptPrinted()
            );
        }
    }

    // ===================== RECEIPT =====================
    private boolean tryPrintReceipt(
            User user,
            TransactionType type,
            int amount,
            Map<Integer, Integer> notes
    ) {
        if (atm.getReceiptPaper() <= 0) {
            System.out.println("⚠ No receipt paper");
            return false;
        }

        if (atm.getInk() <= 0) {
            System.out.println("⚠ No ink");
            return false;
        }

        atm.useReceiptPaper();
        atm.useInk();

        printReceipt(user, type, amount, notes);
        return true;
    }

    private void printReceipt(User user, TransactionType type, int amount, Map<Integer, Integer> notes) {
        System.out.println("\n====== RECEIPT ======");
        System.out.println("User: " + user.getUsername());
        System.out.println("Transaction: " + type);
        System.out.println("Amount: " + amount);
        if (notes != null && !notes.isEmpty()) {
            System.out.println("Banknotes:");
            for (Map.Entry<Integer, Integer> entry : notes.entrySet()) {
                System.out.println("  " + entry.getKey() + " x " + entry.getValue());
            }
        }
        System.out.println("Balance: " + user.getBalance());
        System.out.println("Date: " + LocalDateTime.now());
        System.out.println("=====================\n");
    }

    private Map<Integer, Integer> buildDepositNotes(int amount) {
        int remaining = amount;
        int[] denoms = {200, 100, 50, 20, 10};
        Map<Integer, Integer> notes = new LinkedHashMap<>();

        for (int denom : denoms) {
            int count = remaining / denom;
            if (count > 0) {
                notes.put(denom, count);
                remaining -= denom * count;
            }
        }
        return notes;
    }

    private void addCashToAtm(Map<Integer, Integer> notes) {
        for (Map.Entry<Integer, Integer> entry : notes.entrySet()) {
            atm.addCash(entry.getKey(), entry.getValue());
        }
    }
}
