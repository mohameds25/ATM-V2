package services;

import entities.ATM;
import repositories.ATMRepository;
import repositories.UserRepository;
import utils.JsonUtils;
import org.json.JSONObject;

import java.util.Scanner;

public class TechnicianService {

    private static final String TECHNICIAN_FILE = "data/technician.json";

    private final ATM atm;
    private final ATMRepository atmRepository;
    private final UserRepository userRepository;

    public TechnicianService(ATM atm,
                             ATMRepository atmRepository,
                             UserRepository userRepository) {
        this.atm = atm;
        this.atmRepository = atmRepository;
        this.userRepository = userRepository;
    }

    // ================= LOGIN =================
    public boolean login(Scanner scanner) {

        JSONObject tech = JsonUtils.readJSON(TECHNICIAN_FILE);
        if (tech == null) {
            System.out.println("❌ Technician file not found");
            return false;
        }

        System.out.print("Technician username: ");
        String username = scanner.nextLine();

        System.out.print("Technician password: ");
        String password = scanner.nextLine();

        if (tech.getString("username").equals(username)
                && tech.getString("pin").equals(password)) {
            System.out.println("✅ Technician login successful");
            return true;
        }

        System.out.println("❌ Invalid technician credentials");
        return false;
    }

    // ================= VIEW STATUS =================
    public void viewATMStatus() {
        System.out.println("\n===== ATM STATUS =====");
        System.out.println("💵 Total Cash: " + atm.getTotalCash());
        System.out.println("💸 Banknotes:");
        var cash = atm.getCash();
        int[] denoms = {200, 100, 50, 20, 10};
        for (int denom : denoms) {
            System.out.println("   " + denom + " -> " + cash.getOrDefault(denom, 0));
        }
        System.out.println("🧾 Receipt Paper: " + atm.getReceiptPaper());
        System.out.println("🖋 Ink Level: " + atm.getInk());
        System.out.println("🧱 Hardware Version: " + atm.getHardwareVersion());
        System.out.println("💾 Firmware Version: " + atm.getFirmwareVersion());
    }

    // ================= REFILLS =================
    public void refillCash(int denomination, int quantity) {
        atm.addCash(denomination, quantity);
        atmRepository.saveATM(atm);
        System.out.println("✅ Cash refilled");
    }

    public void refillPaper(int amount) {
        atm.refillPaper(amount);
        atmRepository.saveATM(atm);
        System.out.println("✅ Receipt paper refilled");
    }

    public void refillInk(int amount) {
        atm.refillInk(amount);
        atmRepository.saveATM(atm);
        System.out.println("✅ Ink refilled");
    }

    // ================= RESET USER =================
    public void resetUserAttempts(String username) {
        var user = userRepository.findByUsername(username);
        if (user == null) {
            System.out.println("❌ User not found");
            return;
        }

        user.resetFailedAttempts();
        user.unlock();
        userRepository.update(user);
        System.out.println("✅ User unlocked & attempts reset");
    }

    // ================= NEW FEATURES =================
    public void upgradeHardware() {
        atm.upgradeHardware();
        atmRepository.saveATM(atm);
        System.out.println("🧱 Hardware upgraded to version "
                + atm.getHardwareVersion());
    }

    public void upgradeFirmware() {
        atm.upgradeFirmware();
        atmRepository.saveATM(atm);
        System.out.println("💾 Firmware upgraded to version "
                + atm.getFirmwareVersion());
    }

    // ================= DIAGNOSTICS =================
    public boolean runDiagnostics() {
        boolean ok = true;

        ok = ok && atm.getTotalCash() >= 0;
        ok = ok && atm.getReceiptPaper() >= 0;
        ok = ok && atm.getInk() >= 0;
        ok = ok && atm.getHardwareVersion() > 0;
        ok = ok && atm.getFirmwareVersion() > 0;

        if (ok) {
            System.out.println("✅ Diagnostics passed");
        } else {
            System.out.println("❌ Diagnostics failed");
        }

        return ok;
    }
}
