package cl.ufro.biblioteca.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespuestaPrestamo(
        boolean valido,
        String mensaje,
        List<ErrorCampo> errores,
        String timestamp
) {
    public static RespuestaPrestamo exitosa(String timestamp) {
        return new RespuestaPrestamo(true, "Préstamo validado correctamente", null, timestamp);
    }

    public static RespuestaPrestamo fallida(List<ErrorCampo> errores, String timestamp) {
        return new RespuestaPrestamo(false, null, errores, timestamp);
    }
}
