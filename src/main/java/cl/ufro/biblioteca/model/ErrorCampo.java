package cl.ufro.biblioteca.model;

/**
 * Representa un error de validación asociado a un campo de la solicitud.
 */
public record ErrorCampo(String campo, String mensaje) {
}
