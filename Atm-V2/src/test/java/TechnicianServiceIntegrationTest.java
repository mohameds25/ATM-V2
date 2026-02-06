import org.junit.jupiter.api.Test;
import repositories.ATMRepository;
import repositories.UserRepository;
import services.TechnicianService;
import entities.ATM;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TechnicianServiceIntegrationTest {

    @Test
    void technicianCanRunDiagnostics() {

        ATMRepository atmRepository = new InMemoryATMRepository();
        UserRepository userRepository = new InMemoryUserRepository();
        ATM atm = atmRepository.loadATM();
        TechnicianService technicianService =
                new TechnicianService(atm, atmRepository, userRepository);

        boolean diagnosticsResult = technicianService.runDiagnostics();

        assertTrue(diagnosticsResult);
    }
}
