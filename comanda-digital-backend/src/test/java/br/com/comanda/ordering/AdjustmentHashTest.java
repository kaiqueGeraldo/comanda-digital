package br.com.comanda.ordering;

import br.com.comanda.shared.Idempotency;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AdjustmentHashTest {
    private final UUID target=UUID.fromString("00000000-0000-4000-8000-000000000001");
    private final UUID other=UUID.fromString("00000000-0000-4000-8000-000000000002");
    private final Idempotency keys=new Idempotency(null,new tools.jackson.databind.ObjectMapper());

    private String hash(String operation,Object input) {
        var request=new Idempotency.Request<>(UUID.randomUUID(),input);
        return HexFormat.of().formatHex(keys.prepare(UUID.randomUUID(),UUID.randomUUID(),operation,target,request).hash());
    }

    @Test void stableCanonicalPayload() {
        assertEquals("ef06ee997ba4b60d8b69f0357efe0271f5f79c08cdafa95e5a412efafd2ff6d6",
                hash("TRANSFER_TABLE",new Adjustments.Transfer(0L,target,other,"01","12",null)));
        assertEquals("633044570fd8a4b977d1edfe8ed6f8c2f943a6b66564cacce22f190ac8c89fc5",
                hash("REQUEST_CANCELLATION",new Adjustments.Request(other,1L,0L,1,"Erro",false)));
        assertEquals("51eb025e48ec82d5606c15abe57048c871ba4eb74814064900b9f257b2b3b501",
                hash("DECIDE_CANCELLATION",new Adjustments.Decision(other,target,2L,1L,0L,"APPROVE",null)));
    }
}
