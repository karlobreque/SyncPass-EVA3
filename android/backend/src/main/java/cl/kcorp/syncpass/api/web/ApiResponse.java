package cl.kcorp.syncpass.api.web;

/** Envoltorio único de respuestas: { "data": ... } (contrato consumido por la web). */
public record ApiResponse<T>(T data) {

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data);
    }
}
