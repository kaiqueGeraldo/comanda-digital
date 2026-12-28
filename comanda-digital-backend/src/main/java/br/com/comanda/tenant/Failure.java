package br.com.comanda.tenant;

import java.util.Map;

final class Failure extends RuntimeException {
    final int status;
    final Map<String,?> problem;

    Failure(int status, String code, String message) {
        this.status = status;
        problem = Map.of("code", code, "message", message);
    }

    private Failure(String field) {
        status = 400;
        problem = Map.of("code", "VALIDATION_ERROR", "message", "Confira os dados informados.",
                "fields", Map.of(field, "Confira este campo."));
    }

    static Failure invalid(String field) { return new Failure(field); }
}
