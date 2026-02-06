package services;

import entities.User;
import repositories.UserRepository;

import java.util.Scanner;

public class AuthenticationService {

    private static final int MAX_ATTEMPTS = 3;
    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ===================== LOGIN =====================
    public User authenticate(Scanner scanner) {

        System.out.print("Username: ");
        String username = scanner.nextLine();

        User user = userRepository.findByUsername(username);

        if (user == null) {
            System.out.println("❌ User not found");
            return null;
        }

        if (user.isLocked()) {
            System.out.println("🔒 Account is locked");
            return null;
        }

        System.out.print("PIN: ");
        String pin = scanner.nextLine();

        if (user.getPin().equals(pin)) {
            user.setFailedAttempts(0);
            userRepository.update(user);
            System.out.println("✅ Login successful");
            return user;
        }

        // ❌ Wrong PIN
        int attempts = user.getFailedAttempts() + 1;
        user.setFailedAttempts(attempts);

        if (attempts >= MAX_ATTEMPTS) {
            user.setLocked(true);
            System.out.println("🔒 Account locked after 3 failed attempts");
        } else {
            System.out.println("❌ Wrong PIN (" + attempts + "/3)");
        }

        userRepository.update(user);
        return null;
    }
}