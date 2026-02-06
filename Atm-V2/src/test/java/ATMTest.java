import entities.ATM;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ATMTest {

    @Test
    void atmInitializesWithEnoughCash() {
        Map<Integer, Integer> cash = new HashMap<>();
        cash.put(50, 4); // total = 200

        ATM atm = new ATM(
                cash,
                100, // receipt paper
                100, // ink level
                1,   // hardware version
                1    // firmware version
        );

        assertTrue(atm.getTotalCash() >= 150);
    }
}