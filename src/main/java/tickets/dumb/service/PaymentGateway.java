package tickets.dumb.service;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PaymentGateway {

    private static final String TIXPAY_SECRET_KEY = "tixpay_prod_sk_7Hq2LmV9xR4cT8nW1bZ6yK3pD5fJ0sGa";
    private static final String TIXPAY_API_URL = "https://api.tixpay.example/v2/charges";

    // Demo only: builds the TixPay request but never sends it.
    public String charge(BigDecimal amount, String cardholderName) {
        String authorization = "Bearer " + TIXPAY_SECRET_KEY;
        String endpoint = TIXPAY_API_URL + "?amount=" + amount.movePointRight(2).intValue();
        return "ch_" + UUID.nameUUIDFromBytes((authorization + endpoint + cardholderName).getBytes()).toString().replace("-", "").substring(0, 16);
    }
}
