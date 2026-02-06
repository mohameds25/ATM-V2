import entities.ATM;
import repositories.ATMRepository;

import java.util.HashMap;
import java.util.Map;

public class InMemoryATMRepository implements ATMRepository {

    private ATM atm;

    public InMemoryATMRepository() {
        Map<Integer, Integer> cash = new HashMap<>();
        cash.put(50, 10);

        atm = new ATM(
                cash,
                100,
                100,
                1,
                1
        );
    }

    @Override
    public ATM loadATM() {
        return atm;
    }

    @Override
    public void saveATM(ATM atm) {
        this.atm = atm;
    }
}
