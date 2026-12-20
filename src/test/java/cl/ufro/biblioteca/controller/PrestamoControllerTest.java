package cl.ufro.biblioteca.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PrestamoControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void deberiaRetornarHttp200YValidoTrueCuandoSolicitudEsValida() throws Exception {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-6,estudiante," + hoy.minusDays(1) + "," + hoy.plusDays(6);
        String body = "{\"cadena\":\"" + cadena + "\"}";

        mockMvc.perform(post("/api/prestamos/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(true))
                .andExpect(jsonPath("$.mensaje").value("Préstamo validado correctamente"))
                .andExpect(jsonPath("$.errores").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void deberiaRetornarHttp200YListaDeErroresCuandoCamposSonInvalidos() throws Exception {
        LocalDate hoy = LocalDate.now();
        String cadena = "INF-0042,20.345.678-5,estudiante," + hoy + "," + hoy.plusDays(8);
        String body = "{\"cadena\":\"" + cadena + "\"}";

        mockMvc.perform(post("/api/prestamos/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(false))
                .andExpect(jsonPath("$.mensaje").doesNotExist())
                .andExpect(jsonPath("$.errores.length()").value(2))
                .andExpect(jsonPath("$.errores[0].campo").value("rut_usuario"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("Dígito verificador incorrecto"))
                .andExpect(jsonPath("$.errores[1].campo").value("fecha_devolucion"))
                .andExpect(jsonPath("$.errores[1].mensaje").value("El plazo excede el máximo permitido para el tipo de usuario"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void deberiaRetornarHttp400CuandoCadenaNoTieneCincoCampos() throws Exception {
        String body = "{\"cadena\":\"INF-0042,20.345.678-6,estudiante\"}";

        mockMvc.perform(post("/api/prestamos/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.valido").value(false))
                .andExpect(jsonPath("$.errores.length()").value(1))
                .andExpect(jsonPath("$.errores[0].campo").value("cadena"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("La cadena debe contener exactamente 5 campos"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void deberiaRetornarHttp400CuandoBodyEsVacio() throws Exception {
        mockMvc.perform(post("/api/prestamos/validar")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.valido").value(false))
                .andExpect(jsonPath("$.errores[0].campo").value("cadena"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("La cadena debe contener exactamente 5 campos"));
    }
}
