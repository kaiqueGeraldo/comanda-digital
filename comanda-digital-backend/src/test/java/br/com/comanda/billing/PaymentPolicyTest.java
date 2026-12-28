package br.com.comanda.billing;

import br.com.comanda.shared.ApiFailure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PaymentPolicyTest {
    @Test void pairedOverrideRequiresManagement() {
        for (String role:new String[]{"OWNER","MANAGER","CASHIER"}) {
            assertDoesNotThrow(()->new Payments.Payment(0L,"CASH","1.00",null,null).validate(role));
            assertThrows(ApiFailure.class,()->new Payments.Payment(0L,"PIX","1.00",false,null).validate(role));
            assertThrows(ApiFailure.class,()->new Payments.Payment(0L,"PIX","1.00",true,"a".repeat(251)).validate(role));
            var request=new Payments.Payment(0L,"PIX","1.00",true,"a".repeat(250));
            if (role.equals("CASHIER")) assertThrows(ApiFailure.class,()->request.validate(role));
            else assertDoesNotThrow(()->request.validate(role));
        }
    }
}
