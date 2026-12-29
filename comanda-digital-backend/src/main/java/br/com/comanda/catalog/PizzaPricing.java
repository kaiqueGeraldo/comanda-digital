package br.com.comanda.catalog;

import br.com.comanda.shared.ApiFailure;
import java.math.*;
import java.util.*;

public final class PizzaPricing {
    private PizzaPricing() {}
    @com.fasterxml.jackson.annotation.JsonPropertyOrder({"sizeId","flavorIds","crustId","addonIds","expectedPricingRule"})
    public record Choice(UUID sizeId,List<UUID> flavorIds,UUID crustId,List<UUID> addonIds,String expectedPricingRule) {
        public void validate() {
            if (sizeId==null || flavorIds==null || flavorIds.isEmpty() || flavorIds.size()>4 ||
                    addonIds==null || addonIds.size()>20 || new HashSet<>(flavorIds).size()!=flavorIds.size() ||
                    new HashSet<>(addonIds).size()!=addonIds.size() || crustId!=null && addonIds.contains(crustId) ||
                    expectedPricingRule==null || !expectedPricingRule.matches("HIGHEST_PRICE|AVERAGE_PRICE"))
                throw ApiFailure.invalid("pizza");
        }
        List<UUID> options() {
            var ids=new ArrayList<UUID>();
            if (crustId!=null) ids.add(crustId);
            ids.addAll(addonIds);
            return ids;
        }
    }
    public record Part(UUID id,String name,String kind,BigDecimal price) {}
    public record Quote(String sizeName,String rule,List<Part> flavors,List<Part> options,BigDecimal base,BigDecimal extras) {
        public BigDecimal unit() { return base.add(extras); }
    }
    public static Quote calculate(String sizeName,int max,String rule,List<Part> flavors,List<Part> options) {
        if (flavors.isEmpty() || flavors.size()>max) throw Sales.unavailable();
        var prices=flavors.stream().map(Part::price);
        var base=switch(rule) {
            case "HIGHEST_PRICE" -> prices.max(BigDecimal::compareTo).orElseThrow();
            case "AVERAGE_PRICE" -> prices.reduce(BigDecimal.ZERO,BigDecimal::add)
                    .divide(BigDecimal.valueOf(flavors.size()),2,RoundingMode.HALF_UP);
            default -> throw new IllegalArgumentException();
        };
        var extras=options.stream().map(Part::price).reduce(new BigDecimal("0.00"),BigDecimal::add);
        return new Quote(sizeName,rule,List.copyOf(flavors),List.copyOf(options),base,extras);
    }
}
