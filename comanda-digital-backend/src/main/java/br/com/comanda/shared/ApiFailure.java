package br.com.comanda.shared;

import java.util.Map;

public final class ApiFailure extends RuntimeException {
    final int status;
    final Errors.Problem problem;

    public ApiFailure(int status, String code, String message) {
        this(status, new Errors.Problem(code, message, null));
    }

    private ApiFailure(int status, Errors.Problem problem) {
        this.status = status;
        this.problem = problem;
    }

    public static ApiFailure invalid(String field) {
        return new ApiFailure(400, new Errors.Problem("VALIDATION_ERROR", "Confira os dados informados.",
                Map.of(field, "Confira este campo.")));
    }

    public static ApiFailure missing() { return new ApiFailure(404,"NOT_FOUND","Cadastro não encontrado."); }
    public static ApiFailure denied() { return new ApiFailure(403,"FORBIDDEN","Acesso negado."); }
    public static ApiFailure revoked() { return new ApiFailure(401, Errors.INVALID); }
}
