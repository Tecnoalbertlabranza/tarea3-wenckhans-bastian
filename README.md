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
