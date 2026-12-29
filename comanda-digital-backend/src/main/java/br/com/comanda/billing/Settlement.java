package br.com.comanda.billing;

import br.com.comanda.shared.ApiFailure;
import java.math.*;
import java.time.*;

final class Settlement {
    static final BigDecimal ZERO=new BigDecimal("0.00");

    static BigDecimal amount(String field,String text,int digits,boolean signed) {
        if (text==null || text.equals("-0.00") || !text.matches((signed?"-?":"")+"(0|[1-9][0-9]{0,"+(digits-1)+"})[.][0-9]{2}"))
            throw ApiFailure.invalid(field);
        return new BigDecimal(text);
    }

    static String checked(BigDecimal value) {
        if (value.scale()!=2 || value.precision()>31)
            throw new ApiFailure(409,"ORDER_LIMIT_EXCEEDED","Valor fora do limite.");
        return value.toPlainString();
    }

    static LocalDate day(Instant at,ZoneId zone,LocalTime cut) {
        var local=at.atZone(zone);
        return local.toLocalDate().minusDays(local.toLocalTime().isBefore(cut)?1:0);
    }

    static BigDecimal fee(BigDecimal subtotal,BigDecimal rate) {
        return subtotal.multiply(rate).movePointLeft(2).setScale(2,RoundingMode.HALF_UP);
    }

    record Portion(BigDecimal applied,BigDecimal change,BigDecimal balance) {}
    static Portion split(BigDecimal balance,BigDecimal received,String method) {
        if (balance.signum()<=0 || received.signum()<=0) throw br.com.comanda.ordering.Commands.invalidState();
        if (!method.equals("CASH") && received.compareTo(balance)>0)
            throw new ApiFailure(409,"AMOUNT_EXCEEDED","O valor supera o saldo.");
        var applied=received.min(balance);
        return new Portion(applied,received.subtract(applied),balance.subtract(applied));
    }
}
