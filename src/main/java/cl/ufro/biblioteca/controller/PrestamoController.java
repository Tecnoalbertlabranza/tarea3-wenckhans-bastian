package cl.ufro.biblioteca.controller;

import cl.ufro.biblioteca.model.ErrorCampo;
import cl.ufro.biblioteca.model.RespuestaPrestamo;
import cl.ufro.biblioteca.model.ResultadoValidacion;
import cl.ufro.biblioteca.model.SolicitudPrestamoRequest;
import cl.ufro.biblioteca.validator.PrestamoValidator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoValidator prestamoValidator;

    public PrestamoController(PrestamoValidator prestamoValidator) {
        this.prestamoValidator = prestamoValidator;
    }

    @PostMapping("/validar")
    public ResponseEntity<RespuestaPrestamo> validar(@RequestBody(required = false) SolicitudPrestamoRequest request) {
        String cadena = request != null ? request.cadena() : null;
        ResultadoValidacion resultado = prestamoValidator.validar(cadena);
        String timestamp = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();

        if (resultado.valido()) {
            return ResponseEntity.ok(RespuestaPrestamo.exitosa(timestamp));
        }

        List<ErrorCampo> errores = resultado.errores();
        if (errores.size() == 1 && "cadena".equals(errores.get(0).campo())) {
            return ResponseEntity.badRequest().body(RespuestaPrestamo.fallida(errores, timestamp));
        }

        return ResponseEntity.ok(RespuestaPrestamo.fallida(errores, timestamp));
    }
}
