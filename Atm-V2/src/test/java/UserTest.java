import entities.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class UserTest {

    @Test
    void userBalanceUpdatesCorrectly() {
        User user = new User("ahmed", "1234", 200.0, 0, false);
        user.withdraw(50);

        assertEquals(150.0, user.getBalance());
    }
}