package br.com.comanda.ordering;

import br.com.comanda.catalog.PizzaPricing;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import static org.junit.jupiter.api.Assertions.*;

class PizzaPricingTest {
    private List<PizzaPricing.Part> parts(String prices) {
        return prices==null?List.of():Arrays.stream(prices.split(" ")).map(p->
                new PizzaPricing.Part(UUID.randomUUID(),"A",null,new BigDecimal(p))).toList();
    }
    @ParameterizedTest @CsvFileSource(resources="/pizza.csv")
    void exact(String rule,String flavors,String options,int quantity,String unit,String total) {
        var quote=PizzaPricing.calculate("G",4,rule,parts(flavors),parts(options));
        assertEquals(unit,quote.unit().toPlainString());
        assertEquals(total,quote.unit().multiply(BigDecimal.valueOf(quantity)).toPlainString());
    }
}
