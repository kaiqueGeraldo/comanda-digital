package br.com.comanda.shared;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.security.*;
import java.util.*;
import java.util.function.Supplier;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.*;

@Service
public record Idempotency(JdbcTemplate jdbc, ObjectMapper mapper) {
    public record Request<T>(UUID key, T body) {}
    public record Reservation(UUID tenant, UUID actor, String operation, UUID key, byte[] hash) {}

    public <T> Request<T> read(HttpServletRequest http, Class<T> type) {
        if (http.getContentType()==null || !http.getContentType().matches("(?i)application/json(?:\\s*;\\s*charset=utf-8)?"))
            throw new ApiFailure(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
        var headers = Collections.list(http.getHeaders("Idempotency-Key"));
        if (headers.size()!=1 || !headers.getFirst().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")
                || http.getQueryString()!=null || !http.getParameterMap().isEmpty()) throw ApiFailure.invalid("request");
        try {
            int limit=128*1024;
            byte[] bytes=http.getInputStream().readNBytes(limit+1);
            if (bytes.length>limit) throw new ApiFailure(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
            var raw=java.nio.charset.StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString();
            JsonNode tree=mapper.readTree(raw);
            if (!tree.isObject()) throw ApiFailure.invalid("request");
            validate(tree);
            return new Request<>(UUID.fromString(headers.getFirst()),mapper.treeToValue(tree,type));
        } catch (IOException | tools.jackson.core.JacksonException | IllegalArgumentException ex) {
            throw ApiFailure.invalid("request");
        }
    }

    public static void validate(JsonNode node) {
        if (node.isFloatingPointNumber()) throw ApiFailure.invalid("request");
        if (node.isNull()) throw ApiFailure.invalid("request");
        if (node.isObject()) {
            for (var entry:node.properties()) {
                if (entry.getKey().endsWith("Id") && (!entry.getValue().isString() ||
                        !entry.getValue().asString().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")))
                    throw ApiFailure.invalid(entry.getKey());
                if (entry.getKey().endsWith("Ids")) {
                    if (!entry.getValue().isArray()) throw ApiFailure.invalid(entry.getKey());
                    for (var id:entry.getValue())
                        if (!id.isString() || !id.asString().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}"))
                            throw ApiFailure.invalid(entry.getKey());
                }
                validate(entry.getValue());
            }
        } else if (node.isArray()) node.forEach(Idempotency::validate);
    }

    // Somente records tipados, com ordem de componentes fixa e UUIDs normalizados.
    private record Payload(String operation, UUID target, Object body) {}
    public Reservation prepare(UUID tenant, UUID actor, String operation, UUID target, Request<?> request) {
        try {
            byte[] bytes=mapper.writeValueAsBytes(new Payload(operation,target,request.body()));
            return new Reservation(tenant,actor,operation,request.key(),MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public ResponseEntity<JsonNode> execute(Reservation r, Runnable authorize, int status, Supplier<?> work) {
        return execute(r,authorize,status,work,()->{});
    }

    public ResponseEntity<JsonNode> execute(Reservation r,Runnable authorize,int status,Supplier<?> work,Runnable replay) {
        UUID id=UUID.randomUUID();
        int inserted=jdbc.update("""
                insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash)
                values (?,?,?,?,?,?) on conflict (tenant_id,actor_id,operation,idempotency_key) do nothing
                """,id,r.tenant,r.actor,r.operation,r.key,r.hash);
        authorize.run();
        if (inserted==0) {
            replay.run();
            authorize.run();
            var row=jdbc.queryForMap("""
                    select request_hash,response_status,response_body::text from idempotency_record
                    where tenant_id=? and actor_id=? and operation=? and idempotency_key=?
                    """,r.tenant,r.actor,r.operation,r.key);
            if (!Arrays.equals(r.hash,(byte[])row.get("request_hash")))
                throw new ApiFailure(409,"IDEMPOTENCY_CONFLICT","Esta chave já foi usada para outra ação.");
            return ResponseEntity.status((int)row.get("response_status")).body(mapper.readTree((String)row.get("response_body")));
        }
        String json=mapper.writeValueAsString(Objects.requireNonNull(work.get()));
        authorize.run();
        if (jdbc.update("update idempotency_record set response_status=?,response_body=?::jsonb where tenant_id=? and id=?",
                status,json,r.tenant,id)!=1) throw new IllegalStateException();
        return ResponseEntity.status(status).body(mapper.readTree(json));
    }
}
