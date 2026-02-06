package entities;

import java.util.HashMap;
import java.util.Map;

public class ATM {

    private Map<Integer, Integer> cash = new HashMap<>();
    private int receiptPaper;
    private int ink;

    // ✅ NEW (V2 FEATURES)
    private int hardwareVersion;
    private int firmwareVersion;

    // ---------- CONSTRUCTOR ----------
    public ATM(Map<Integer, Integer> cash, int receiptPaper, int ink,
               int hardwareVersion, int firmwareVersion) {
        this.cash = cash;
        this.receiptPaper = receiptPaper;
        this.ink = ink;
        this.hardwareVersion = hardwareVersion;
        this.firmwareVersion = firmwareVersion;
    }

    // ---------- CASH ----------
    public Map<Integer, Integer> getCash() {
        return cash;
    }

    public void addCash(int denomination, int qty) {
        cash.put(denomination, cash.getOrDefault(denomination, 0) + qty);
    }

    public int getTotalCash() {
        return cash.entrySet().stream()
                .mapToInt(e -> e.getKey() * e.getValue())
                .sum();
    }

    public boolean canDispense(int amount) {
        if (amount <= 0 || amount > getTotalCash()) {
            return false;
        }

        int remaining = amount;
        int[] denoms = {200, 100, 50, 20, 10};

        for (int denom : denoms) {
            int available = cash.getOrDefault(denom, 0);
            int needed = remaining / denom;
            int used = Math.min(needed, available);
            remaining -= used * denom;
        }

        return remaining == 0;
    }

    public void dispenseCash(int amount) {
        int remaining = amount;
        int[] denoms = {200, 100, 50, 20, 10};

        for (int denom : denoms) {
            int available = cash.getOrDefault(denom, 0);
            int needed = remaining / denom;
            int used = Math.min(needed, available);

            if (used > 0) {
                cash.put(denom, available - used);
                remaining -= used * denom;
            }
        }
    }

    // ---------- RECEIPT ----------
    public int getReceiptPaper() {
        return receiptPaper;
    }

    public void refillPaper(int amount) {
        receiptPaper += amount;
    }

    public void useReceiptPaper() {
        receiptPaper--;
    }

    // ---------- INK ----------
    public int getInk() {
        return ink;
    }

    public void refillInk(int amount) {
        ink += amount;
    }

    public void useInk() {
        ink--;
    }

    // ---------- HARDWARE (V2) ----------
    public int getHardwareVersion() {
        return hardwareVersion;
    }

    public void upgradeHardware() {
        hardwareVersion++;
    }

    // ---------- FIRMWARE (V2) ----------
    public int getFirmwareVersion() {
        return firmwareVersion;
    }

    public void upgradeFirmware() {
        firmwareVersion++;
    }
}
