package cl.ufro.biblioteca.validator;

import cl.ufro.biblioteca.model.ResultadoValidacion;
import org.springframework.stereotype.Component;

/**
 * Validador de solicitudes de préstamo de libros de la Biblioteca Central UFRO.
 */
@Component
public class PrestamoValidator {

    /**
     * Valida una cadena de solicitud con formato:
     * codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion.
     *
     * @param cadena cadena de entrada separada por comas
     * @return resultado de la validación
     */
    public ResultadoValidacion validar(String cadena) {
        throw new UnsupportedOperationException("Validación aún no implementada");
    }
}
