package cl.ufro.biblioteca.validator;

import cl.ufro.biblioteca.model.ErrorCampo;
import cl.ufro.biblioteca.model.ResultadoValidacion;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validador de solicitudes de préstamo de libros de la Biblioteca Central UFRO.
 */
@Component
public class PrestamoValidator {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{2}\\.\\d{3}\\.\\d{3}-[\\dK]$");
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final Map<String, Integer> PLAZOS_MAXIMOS = Map.of(
            "estudiante", 7,
            "funcionario", 10,
            "docente", 14
    );

    private final Set<String> catalogoLibros;

    public PrestamoValidator() {
        this.catalogoLibros = cargarCatalogo();
    }

    /**
     * Valida una cadena de solicitud con formato:
     * codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion.
     *
     * @param cadena cadena de entrada separada por comas
     * @return resultado de la validación
     */
    public ResultadoValidacion validar(String cadena) {
        if (cadena == null) {
            return new ResultadoValidacion(false,
                    List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos")));
        }

        String[] campos = cadena.split(",", -1);
        if (campos.length != 5) {
            return new ResultadoValidacion(false,
                    List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos")));
        }

        List<ErrorCampo> errores = new ArrayList<>();

        // 1. codigo_libro
        String codigo = campos[0];
        if (!PATRON_CODIGO.matcher(codigo).matches()) {
            errores.add(new ErrorCampo("codigo_libro", "Formato de código no válido"));
        } else if (!catalogoLibros.contains(codigo)) {
            errores.add(new ErrorCampo("codigo_libro", "Código no encontrado en el catálogo"));
        }

        // 2. rut_usuario
        String rut = campos[1];
        if (!PATRON_RUT.matcher(rut).matches()) {
            errores.add(new ErrorCampo("rut_usuario", "Formato de RUT no válido"));
        } else if (!digitoVerificadorValido(rut)) {
            errores.add(new ErrorCampo("rut_usuario", "Dígito verificador incorrecto"));
        }

        // 3. tipo_usuario
        String tipoUsuario = campos[2];
        boolean tipoValido = PLAZOS_MAXIMOS.containsKey(tipoUsuario);
        if (!tipoValido) {
            errores.add(new ErrorCampo("tipo_usuario", "Tipo de usuario no válido"));
        }

        // 4. fecha_prestamo
        LocalDate fechaPrestamo = parsearFecha(campos[3]);
        boolean fechaPrestamoValida = false;
        if (fechaPrestamo == null) {
            errores.add(new ErrorCampo("fecha_prestamo", "Formato de fecha no válido"));
        } else if (fechaPrestamo.isAfter(LocalDate.now())) {
            errores.add(new ErrorCampo("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual"));
        } else {
            fechaPrestamoValida = true;
        }

        // 5. fecha_devolucion
        LocalDate fechaDevolucion = parsearFecha(campos[4]);
        if (fechaDevolucion == null) {
            errores.add(new ErrorCampo("fecha_devolucion", "Formato de fecha no válido"));
        } else if (fechaPrestamoValida && tipoValido) {
            if (!fechaDevolucion.isAfter(fechaPrestamo)) {
                errores.add(new ErrorCampo("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"));
            } else {
                long dias = ChronoUnit.DAYS.between(fechaPrestamo, fechaDevolucion);
                if (dias > PLAZOS_MAXIMOS.get(tipoUsuario)) {
                    errores.add(new ErrorCampo("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario"));
                }
            }
        }

        return new ResultadoValidacion(errores.isEmpty(), List.copyOf(errores));
    }

    private Set<String> cargarCatalogo() {
        Set<String> codigos = new HashSet<>();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("libros.csv")) {
            if (is == null) {
                throw new IllegalStateException("No se encontró el archivo libros.csv en resources");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String linea;
                boolean primera = true;
                while ((linea = reader.readLine()) != null) {
                    if (primera) {
                        primera = false;
                        continue;
                    }
                    String[] partes = linea.split(",", 2);
                    if (partes.length > 0 && !partes[0].isBlank()) {
                        codigos.add(partes[0].trim());
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error al leer libros.csv", e);
        }
        return Set.copyOf(codigos);
    }

    private boolean digitoVerificadorValido(String rut) {
        String[] partes = rut.split("-");
        String numero = partes[0].replace(".", "");
        char dvEsperado = partes[1].charAt(0);

        int suma = 0;
        int multiplicador = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += (numero.charAt(i) - '0') * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);
        char dvCalculado;
        if (resto == 11) {
            dvCalculado = '0';
        } else if (resto == 10) {
            dvCalculado = 'K';
        } else {
            dvCalculado = (char) ('0' + resto);
        }
        return dvCalculado == dvEsperado;
    }

    private LocalDate parsearFecha(String texto) {
        try {
            return LocalDate.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
