package cl.ufro.biblioteca.validator;

import cl.ufro.biblioteca.model.ErrorCampo;
import cl.ufro.biblioteca.model.ResultadoValidacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrestamoValidatorTest {

    private PrestamoValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PrestamoValidator();
    }

    // --- Validación de estructura de la cadena ---

    @Test
    void deberiaFallarCuandoCadenaEsNula() {
        ResultadoValidacion resultado = validator.validar(null);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoCadenaTieneMenosDeCincoCampos() {
        ResultadoValidacion resultado = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10");

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoCadenaTieneMasDeCincoCampos() {
        ResultadoValidacion resultado = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,extra");

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos")),
                resultado.errores());
    }

    // --- Casos completamente válidos ---

    @Test
    void deberiaValidarSolicitudCompletaValidaParaEstudianteEnPlazoMaximo() {
        LocalDate hoy = LocalDate.now();
        String prestamo = hoy.minusDays(2).toString();
        String devolucion = hoy.plusDays(5).toString(); // 7 días exactos
        String cadena = "INF-0042,20.345.678-6,estudiante," + prestamo + "," + devolucion;

        ResultadoValidacion resultado = validator.validar(cadena);

        assertTrue(resultado.valido());
        assertTrue(resultado.errores().isEmpty());
    }

    @Test
    void deberiaValidarSolicitudValidaParaFuncionarioEnPlazoMaximoYRutConK() {
        LocalDate hoy = LocalDate.now();
        String prestamo = hoy.toString();
        String devolucion = hoy.plusDays(10).toString(); // 10 días exactos
        String cadena = "MAT-0107,15.000.005-K,funcionario," + prestamo + "," + devolucion;

        ResultadoValidacion resultado = validator.validar(cadena);

        assertTrue(resultado.valido());
        assertTrue(resultado.errores().isEmpty());
    }

    @Test
    void deberiaValidarSolicitudValidaParaDocenteEnPlazoMaximoYRutTerminadoEnCero() {
        LocalDate hoy = LocalDate.now();
        String prestamo = hoy.minusDays(1).toString();
        String devolucion = hoy.plusDays(13).toString(); // 14 días exactos
        String cadena = "HIS-0500,19.876.543-0,docente," + prestamo + "," + devolucion;

        ResultadoValidacion resultado = validator.validar(cadena);

        assertTrue(resultado.valido());
        assertTrue(resultado.errores().isEmpty());
    }

    // --- Regla 1: codigo_libro ---

    @Test
    void deberiaFallarCuandoCodigoLibroNoCumpleFormato() {
        LocalDate hoy = LocalDate.now();
        String cadena = "inf-0042,20.345.678-6,estudiante," + hoy + "," + hoy.plusDays(3);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("codigo_libro", "Formato de código no válido")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoCodigoLibroNoExisteEnCatalogo() {
        LocalDate hoy = LocalDate.now();
        String cadena = "BIO-9999,20.345.678-6,estudiante," + hoy + "," + hoy.plusDays(3);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("codigo_libro", "Código no encontrado en el catálogo")),
                resultado.errores());
    }

    // --- Regla 2: rut_usuario ---

    @Test
    void deberiaFallarCuandoRutNoCumpleFormato() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0001,20345678-6,estudiante," + hoy + "," + hoy.plusDays(3);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("rut_usuario", "Formato de RUT no válido")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoRutTieneKMinuscula() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0001,15.000.005-k,estudiante," + hoy + "," + hoy.plusDays(3);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("rut_usuario", "Formato de RUT no válido")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoDigitoVerificadorRutEsIncorrecto() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0001,20.345.678-5,estudiante," + hoy + "," + hoy.plusDays(3);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("rut_usuario", "Dígito verificador incorrecto")),
                resultado.errores());
    }

    // --- Regla 3: tipo_usuario ---

    @Test
    void deberiaFallarCuandoTipoUsuarioNoEsValido() {
        LocalDate hoy = LocalDate.now();
        String cadena = "FIS-0230,20.345.678-6,ESTUDIANTE," + hoy + "," + hoy.plusDays(3);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("tipo_usuario", "Tipo de usuario no válido")),
                resultado.errores());
    }

    // --- Regla 4: fecha_prestamo ---

    @Test
    void deberiaFallarCuandoFechaPrestamoEsInexistenteEnCalendario() {
        LocalDate hoy = LocalDate.now();
        String cadena = "QUI-0015,20.345.678-6,estudiante,2026-02-30," + hoy.plusDays(3);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_prestamo", "Formato de fecha no válido")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoFechaPrestamoEsPosteriorAHoy() {
        LocalDate manana = LocalDate.now().plusDays(1);
        String cadena = "QUI-0015,20.345.678-6,estudiante," + manana + "," + manana.plusDays(3);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual")),
                resultado.errores());
    }

    // --- Regla 5: fecha_devolucion ---

    @Test
    void deberiaFallarCuandoFechaDevolucionTieneFormatoInvalido() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,estudiante," + hoy + ",2026-04-31";

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_devolucion", "Formato de fecha no válido")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoFechaDevolucionEsIgualAFechaPrestamo() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,estudiante," + hoy + "," + hoy;

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoFechaDevolucionEsAnteriorAFechaPrestamo() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,estudiante," + hoy + "," + hoy.minusDays(1);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoPlazoExcedeMaximoParaEstudiante() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,estudiante," + hoy + "," + hoy.plusDays(8);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoPlazoExcedeMaximoParaFuncionario() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,funcionario," + hoy + "," + hoy.plusDays(11);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")),
                resultado.errores());
    }

    @Test
    void deberiaFallarCuandoPlazoExcedeMaximoParaDocente() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,docente," + hoy + "," + hoy.plusDays(15);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")),
                resultado.errores());
    }

    @Test
    void deberiaValidarSoloFormatoDeFechaDevolucionCuandoTipoUsuarioEsInvalido() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,invitado," + hoy + "," + hoy.plusDays(30);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("tipo_usuario", "Tipo de usuario no válido")),
                resultado.errores());
    }

    @Test
    void deberiaValidarSoloFormatoDeFechaDevolucionCuandoFechaPrestamoEsInvalida() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,estudiante,2026-02-30," + hoy;

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(new ErrorCampo("fecha_prestamo", "Formato de fecha no válido")),
                resultado.errores());
    }

    // --- Múltiples errores simultáneos en orden ---

    @Test
    void deberiaReportarMultiplesErroresEnOrdenDeLosCampos() {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-5,estudiante," + hoy + "," + hoy.plusDays(8);

        ResultadoValidacion resultado = validator.validar(cadena);

        assertFalse(resultado.valido());
        assertEquals(List.of(
                new ErrorCampo("rut_usuario", "Dígito verificador incorrecto"),
                new ErrorCampo("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")
        ), resultado.errores());
    }
}
