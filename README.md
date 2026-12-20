# Validación de Préstamos de Libros — Biblioteca Central UFRO

Sistema REST en Spring Boot (Java 21) para la validación de solicitudes de préstamo de libros de la comunidad universitaria (Tarea 3 - Ingeniería de Software).

- **Estudiante:** Bastian Wenckhans
- **Usuario de GitHub:** `Tecnoalbertlabranza`
- **Repositorio:** https://github.com/Tecnoalbertlabranza/tarea3-wenckhans-bastian

---

## Requisitos técnicos

- Java 21
- Maven 3.9+
- Spring Boot 4.1.1 (`spring-boot-starter-web`, `spring-boot-starter-test`, `jacoco-maven-plugin`)

---

## Ejecución del proyecto y pruebas

```bash
# Ejecutar pruebas unitarias y de integración (genera reporte JaCoCo)
mvn test

# Levantar la aplicación en http://localhost:8080
mvn spring-boot:run
```

---

## Uso del endpoint

**`POST /api/prestamos/validar`**

### Ejemplo con `curl` (solicitud válida)

```bash
curl -s -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

Respuesta esperada (`HTTP 200`):

```json
{
  "valido": true,
  "mensaje": "Préstamo validado correctamente",
  "timestamp": "2026-12-20T18:00:00Z"
}
```

---

## Informe SonarQube

| Métrica | Antes | Después |
| --- | --- | --- |
| Bugs | 1 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 92.1% | 91.7% |
| Code Smells | 1 | 0 |

| Commit | Problema reportado por SonarQube | Cambio realizado |
| --- | --- | --- |
| `989528c` | `java:S2677` — Valor retornado por `readLine()` descartado sin almacenar en `PrestamoValidator` | Se almacenó el encabezado leído en una variable y se validó que no sea nulo ni vacío en `cargarCatalogoDesdeRecurso()` |
| `62dca54` | `java:S5976` — Tres pruebas similares para cantidad de campos en `PrestamoValidatorTest` | Se unificaron en una prueba parametrizada con `@ParameterizedTest`, `@NullSource` y `@ValueSource` |

