package repositories.json;

import entities.ATM;
import org.json.JSONObject;
import repositories.ATMRepository;
import utils.JsonUtils;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class JsonATMRepository implements ATMRepository {

    private static final String ATM_FILE = "data/atm.json";

    @Override
    public ATM loadATM() {

        JSONObject root = JsonUtils.readJSON(ATM_FILE);

        // ---------- CREATE DEFAULT ATM IF FILE MISSING ----------
        if (root == null) {
            ATM atm = new ATM(
                    new HashMap<>(), // cash
                    50,              // receipt paper
                    50,              // ink
                    1,               // hardware version
                    1                // firmware version
            );
            saveATM(atm);
            return atm;
        }

        // ---------- LOAD CASH ----------
        Map<Integer, Integer> cash = new HashMap<>();
        JSONObject cashObj = root.getJSONObject("cash");

        Iterator<String> keys = cashObj.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            cash.put(Integer.parseInt(key), cashObj.getInt(key));
        }

        // ---------- LOAD OTHER VALUES ----------
        int receiptPaper = root.getInt("receiptPaper");
        int ink = root.getInt("ink");

        // V2 fields (safe default if missing)
        int hardwareVersion = root.optInt("hardwareVersion", 1);
        int firmwareVersion = root.optInt("firmwareVersion", 1);

        return new ATM(
                cash,
                receiptPaper,
                ink,
                hardwareVersion,
                firmwareVersion
        );
    }

    @Override
    public void saveATM(ATM atm) {

        JSONObject root = new JSONObject();

        // ---------- CASH ----------
        JSONObject cashObj = new JSONObject();
        for (Map.Entry<Integer, Integer> e : atm.getCash().entrySet()) {
            cashObj.put(String.valueOf(e.getKey()), e.getValue());
        }

        root.put("cash", cashObj);
        root.put("receiptPaper", atm.getReceiptPaper());
        root.put("ink", atm.getInk());

        // V2 fields
        root.put("hardwareVersion", atm.getHardwareVersion());
        root.put("firmwareVersion", atm.getFirmwareVersion());

        JsonUtils.writeFile(ATM_FILE, root.toString(4));
    }
}