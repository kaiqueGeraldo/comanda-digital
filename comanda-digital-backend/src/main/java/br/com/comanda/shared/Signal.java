package br.com.comanda.shared;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.*;

public record Signal(UUID tenant, Set<Channel> channels, Change change) {
    public enum Channel { S, K, C }
    public record Line(UUID itemId, String destination) {}
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Change(UUID eventId, String type, Instant occurredAt, UUID orderId, UUID batchId,
                         List<Line> items, UUID itemId, String destination, UUID tableId) {}

    public static Signal order(UUID tenant, String type, UUID order) {
        return new Signal(tenant, type.equals("SHIFT_MOVEMENT_RECORDED") ? Set.of(Channel.C) : Set.of(Channel.S,Channel.C),
                new Change(UUID.randomUUID(),type,Instant.now(),order,null,null,null,null,null));
    }

    public static Signal batch(UUID tenant, UUID order, UUID batch, Instant sent, List<Line> items) {
        return new Signal(tenant,Set.of(Channel.values()),new Change(UUID.randomUUID(),"ORDER_BATCH_SENT",
                sent,order,batch,List.copyOf(items),null,null,null));
    }

    public static Signal item(UUID tenant, String type, UUID order, UUID item, String destination, Instant changed) {
        return new Signal(tenant,type.equals("ITEM_DELIVERED") ? Set.of(Channel.S,Channel.C) : Set.of(Channel.values()),
                new Change(UUID.randomUUID(),type,changed,order,null,null,item,destination,null));
    }

    public static Signal table(UUID tenant, String type, UUID table) {
        var channels = switch (type) {
            case "QUEUE_LABEL_CHANGED" -> Set.of(Channel.K);
            case "TABLE_LABEL_CHANGED" -> Set.of(Channel.S,Channel.C);
            default -> Set.of(Channel.S);
        };
        return new Signal(tenant,channels,new Change(UUID.randomUUID(),type,Instant.now(),null,null,null,null,null,table));
    }
}
