package entities;

public class User {

    private String username;
    private String pin;
    private double balance;

    private int failedAttempts;
    private boolean locked;

    // ================= CONSTRUCTOR =================
    public User(String username, String pin, double balance) {
        this.username = username;
        this.pin = pin;
        this.balance = balance;
        this.failedAttempts = 0;
        this.locked = false;
    }

    // Used by JsonUserRepository
    public User(String username, String pin, double balance, int failedAttempts, boolean locked) {
        this.username = username;
        this.pin = pin;
        this.balance = balance;
        this.failedAttempts = failedAttempts;
        this.locked = locked;
    }

    // ================= GETTERS =================
    public String getUsername() {
        return username;
    }

    public String getPin() {
        return pin;
    }

    public double getBalance() {
        return balance;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public boolean isLocked() {
        return locked;
    }

    // ================= SETTERS =================
    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void withdraw(double amount) {
        this.balance -= amount;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public void resetFailedAttempts() {
        this.failedAttempts = 0;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public void unlock() {
        this.locked = false;
    }
}
