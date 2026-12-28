package br.com.comanda.identity;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class Tokens {
    private final Algorithm algorithm;
    private final Accounts accounts;
    private final Duration ttl;

    Tokens(@Value("${JWT_SECRET:}") String secret, @Value("${JWT_TTL_HOURS:12}") int hours, Accounts accounts) {
        if (!secret.equals(secret.strip()) || secret.strip().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET requer pelo menos 32 bytes UTF-8 e não aceita espaços nas pontas.");
        }
        if (hours <= 0) throw new IllegalStateException("JWT_TTL_HOURS deve ser positivo.");
        ttl = Duration.ofHours(hours);
        algorithm = Algorithm.HMAC256(secret);
        this.accounts = accounts;
    }

    record LoginResult(Identity identity, String token, long expiresAt) {}

    LoginResult issue(Account account) {
        Identity identity = account.identity();
        Instant expiry = Instant.now().plus(ttl);
        String token = JWT.create().withJWTId(UUID.randomUUID().toString())
                .withIssuer("comanda-digital").withSubject(account.id.toString())
                .withClaim("role", account.role)
                .withClaim("tenant_id", Objects.toString(identity.tenantId(), "global"))
                .withClaim("auth_version", account.authVersion)
                .withExpiresAt(expiry).sign(algorithm);
        return new LoginResult(identity, token, expiry.getEpochSecond());
    }

    Account authenticate(String bearer) {
        if (bearer == null || !bearer.startsWith("Bearer ")) return null;
        try {
            var jwt = JWT.require(algorithm).withIssuer("comanda-digital").withClaimPresence("exp")
                    .build().verify(bearer.substring(7));
            if (jwt.getSubject() == null || jwt.getExpiresAt() == null) return null;
            return accounts.findById(UUID.fromString(jwt.getSubject()))
                    .filter(Account::enabled)
                    .filter(a -> a.role.equals(jwt.getClaim("role").asString()))
                    .filter(a -> Objects.toString(a.identity().tenantId(), "global").equals(jwt.getClaim("tenant_id").asString()))
                    .filter(a -> Objects.equals(a.authVersion, jwt.getClaim("auth_version").asLong()))
                    .map(a -> { a.expiresAt = jwt.getExpiresAtAsInstant(); return a; })
                    .orElse(null);
        } catch (JWTVerificationException | IllegalArgumentException e) {
            return null;
        }
    }
}
