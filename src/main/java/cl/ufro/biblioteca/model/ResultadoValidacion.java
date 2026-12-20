package cl.ufro.biblioteca.model;

import java.util.List;

/**
 * Resultado de validar una solicitud de préstamo de libro.
 */
public record ResultadoValidacion(boolean valido, List<ErrorCampo> errores) {
}
