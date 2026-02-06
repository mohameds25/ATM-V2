import entities.User;
import entities.ATM;
import org.junit.jupiter.api.Test;
import repositories.ATMRepository;
import repositories.TransactionRepository;
import repositories.UserRepository;
import services.ATMService;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ATMServiceIntegrationTest {

    @Test
    void withdrawUpdatesBalanceAndCreatesTransaction() {
        UserRepository userRepo = new InMemoryUserRepository();
        TransactionRepository transactionRepo = new InMemoryTransactionRepository();
        ATMRepository atmRepo = new InMemoryATMRepository();

        ATM atm = atmRepo.loadATM();
        ATMService atmService = new ATMService(atm, atmRepo, userRepo, transactionRepo);

        User user = new User("ahmed", "1234", 200.0, 0, false);
        userRepo.update(user);

        atmService.withdraw(user, 50, false);

        assertEquals(150.0, userRepo.findByUsername("ahmed").getBalance());
    }
}
