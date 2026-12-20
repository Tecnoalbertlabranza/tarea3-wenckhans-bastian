package cl.ufro.biblioteca.validator;

import cl.ufro.biblioteca.model.ErrorCampo;
import cl.ufro.biblioteca.model.ResultadoValidacion;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class PrestamoValidator {

    private static final int CANTIDAD_CAMPOS = 5;
    private static final String CAMPO_FECHA_DEVOLUCION = "fecha_devolucion";
    private static final String MSG_FORMATO_FECHA = "Formato de fecha no válido";
    private static final String MSG_CANTIDAD_CAMPOS = "La cadena debe contener exactamente 5 campos";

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
    private final Clock clock;

    public PrestamoValidator() {
        this(cargarCatalogoDesdeRecurso(), Clock.systemDefaultZone());
    }

    PrestamoValidator(Set<String> catalogoLibros, Clock clock) {
        this.catalogoLibros = Set.copyOf(catalogoLibros);
        this.clock = clock;
    }

    public ResultadoValidacion validar(String cadena) {
        if (cadena == null) {
            return errorEstructura();
        }

        String[] campos = cadena.split(",", -1);
        if (campos.length != CANTIDAD_CAMPOS) {
            return errorEstructura();
        }

        List<ErrorCampo> errores = new ArrayList<>();

        validarCodigoLibro(campos[0]).ifPresent(errores::add);
        validarRutUsuario(campos[1]).ifPresent(errores::add);

        Optional<ErrorCampo> errorTipo = validarTipoUsuario(campos[2]);
        errorTipo.ifPresent(errores::add);

        Optional<ErrorCampo> errorFechaPrestamo = validarFechaPrestamo(campos[3]);
        errorFechaPrestamo.ifPresent(errores::add);

        LocalDate fechaPrestamoValida = errorFechaPrestamo.isEmpty() ? parsearFecha(campos[3]).orElse(null) : null;
        Integer plazoMaximo = errorTipo.isEmpty() ? PLAZOS_MAXIMOS.get(campos[2]) : null;
        validarFechaDevolucion(campos[4], fechaPrestamoValida, plazoMaximo).ifPresent(errores::add);

        return new ResultadoValidacion(errores.isEmpty(), List.copyOf(errores));
    }

    private ResultadoValidacion errorEstructura() {
        return new ResultadoValidacion(false, List.of(new ErrorCampo("cadena", MSG_CANTIDAD_CAMPOS)));
    }

    private Optional<ErrorCampo> validarCodigoLibro(String codigo) {
        if (!PATRON_CODIGO.matcher(codigo).matches()) {
            return Optional.of(new ErrorCampo("codigo_libro", "Formato de código no válido"));
        }
        if (!catalogoLibros.contains(codigo)) {
            return Optional.of(new ErrorCampo("codigo_libro", "Código no encontrado en el catálogo"));
        }
        return Optional.empty();
    }

    private Optional<ErrorCampo> validarRutUsuario(String rut) {
        if (!PATRON_RUT.matcher(rut).matches()) {
            return Optional.of(new ErrorCampo("rut_usuario", "Formato de RUT no válido"));
        }
        if (!digitoVerificadorValido(rut)) {
            return Optional.of(new ErrorCampo("rut_usuario", "Dígito verificador incorrecto"));
        }
        return Optional.empty();
    }

    private Optional<ErrorCampo> validarTipoUsuario(String tipoUsuario) {
        if (!PLAZOS_MAXIMOS.containsKey(tipoUsuario)) {
            return Optional.of(new ErrorCampo("tipo_usuario", "Tipo de usuario no válido"));
        }
        return Optional.empty();
    }

    private Optional<ErrorCampo> validarFechaPrestamo(String textoFecha) {
        Optional<LocalDate> fecha = parsearFecha(textoFecha);
        if (fecha.isEmpty()) {
            return Optional.of(new ErrorCampo("fecha_prestamo", MSG_FORMATO_FECHA));
        }
        if (fecha.get().isAfter(LocalDate.now(clock))) {
            return Optional.of(new ErrorCampo("fecha_prestamo",
                    "La fecha de préstamo no puede ser posterior a la fecha actual"));
        }
        return Optional.empty();
    }

    private Optional<ErrorCampo> validarFechaDevolucion(String textoFecha, LocalDate fechaPrestamo, Integer plazoMaximo) {
        Optional<LocalDate> fechaDevolucion = parsearFecha(textoFecha);
        if (fechaDevolucion.isEmpty()) {
            return Optional.of(new ErrorCampo(CAMPO_FECHA_DEVOLUCION, MSG_FORMATO_FECHA));
        }
        if (fechaPrestamo == null || plazoMaximo == null) {
            return Optional.empty();
        }
        if (!fechaDevolucion.get().isAfter(fechaPrestamo)) {
            return Optional.of(new ErrorCampo(CAMPO_FECHA_DEVOLUCION,
                    "La fecha de devolución debe ser posterior a la fecha de préstamo"));
        }
        long dias = ChronoUnit.DAYS.between(fechaPrestamo, fechaDevolucion.get());
        if (dias > plazoMaximo) {
            return Optional.of(new ErrorCampo(CAMPO_FECHA_DEVOLUCION,
                    "El plazo excede el máximo permitido para el tipo de usuario"));
        }
        return Optional.empty();
    }

    private static Set<String> cargarCatalogoDesdeRecurso() {
        Set<String> codigos = new HashSet<>();
        try (InputStream is = PrestamoValidator.class.getClassLoader().getResourceAsStream("libros.csv")) {
            if (is == null) {
                throw new IllegalStateException("No se encontró el archivo libros.csv en resources");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String encabezado = reader.readLine();
                if (encabezado == null || encabezado.isBlank()) {
                    return Set.of();
                }
                String linea;
                while ((linea = reader.readLine()) != null) {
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
        char dvCalculado = switch (resto) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> (char) ('0' + resto);
        };
        return dvCalculado == dvEsperado;
    }

    private Optional<LocalDate> parsearFecha(String texto) {
        try {
            return Optional.of(LocalDate.parse(texto, FORMATO_FECHA));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
