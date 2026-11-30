package com.jc.appfinanzas;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jc.appfinanzas.entity.Cuenta;
import com.jc.appfinanzas.repository.CuentaRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ProcesosDeNegocioTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private CuentaRepository cuentaRepository;

    private String bearer;
    private int idCuentaSoles1;
    private int idCuentaSoles2;
    private int idCuentaDolares;

    @BeforeEach
    void setup() throws Exception {
        jdbc.update("delete from cuotas_prestamo");
        jdbc.update("delete from prestamos");
        jdbc.update("delete from transacciones");
        jdbc.update("delete from usuario_rol");
        jdbc.update("delete from categorias");
        jdbc.update("delete from cuentas");
        jdbc.update("delete from usuarios");

        // Registrar y autenticar
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test-user\",\"password\":\"secreto123\"}"))
                .andExpect(status().isCreated());

        var login = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test-user\",\"password\":\"secreto123\"}"))
                .andExpect(status().isOk()).andReturn();

        String token = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(login.getResponse().getContentAsString()).get("token").asText();
        bearer = "Bearer " + token;

        Cuenta c1 = cuentaRepository.save(new Cuenta(0, "BCP Soles", "AHORROS", 3000.0, "PEN"));
        Cuenta c2 = cuentaRepository.save(new Cuenta(0, "BBVA Soles", "CORRIENTE", 500.0, "PEN"));
        Cuenta c3 = cuentaRepository.save(new Cuenta(0, "Interbank USD", "AHORROS", 100.0, "USD"));

        idCuentaSoles1 = c1.getId();
        idCuentaSoles2 = c2.getId();
        idCuentaDolares = c3.getId();
    }

    @Test
    @DisplayName("Proceso 1: Transferencia exitosa entre cuentas de la misma moneda")
    void testTransferenciaExitosa() throws Exception {
        String body = String.format("{\"cuentaOrigenId\":%d,\"cuentaDestinoId\":%d,\"monto\":500.0,\"concepto\":\"Aporte ahorro\"}",
                idCuentaSoles1, idCuentaSoles2);

        mockMvc.perform(post("/api/operaciones/transferir")
                .header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exito").value(true));
    }

    @Test
    @DisplayName("Proceso 1: Transferencia rechazada por saldo insuficiente")
    void testTransferenciaSaldoInsuficiente() throws Exception {
        String body = String.format("{\"cuentaOrigenId\":%d,\"cuentaDestinoId\":%d,\"monto\":99999.0,\"concepto\":\"Exceso\"}",
                idCuentaSoles1, idCuentaSoles2);

        mockMvc.perform(post("/api/operaciones/transferir")
                .header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.exito").value(false));
    }

    @Test
    @DisplayName("Proceso 2: Cambio de divisas Soles a Dólares")
    void testCambioDivisas() throws Exception {
        String body = String.format("{\"cuentaOrigenId\":%d,\"cuentaDestinoId\":%d,\"montoOrigen\":375.0,\"tasaCambio\":3.75,\"concepto\":\"Compra USD\"}",
                idCuentaSoles1, idCuentaDolares);

        mockMvc.perform(post("/api/operaciones/divisas")
                .header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exito").value(true));
    }

    @Test
    @DisplayName("Proceso 3: Simulación y Solicitud de Préstamo con Desembolso")
    void testSimulacionYSolicitudPrestamo() throws Exception {
        // Simular
        mockMvc.perform(get("/api/operaciones/prestamos/simular?monto=1200&tasa=12&plazo=6")
                .header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montoPrestado").value(1200.0))
                .andExpect(jsonPath("$.plazoMeses").value(6));

        // Solicitar con desembolso en BCP Soles
        String body = String.format("{\"cuentaDestinoId\":%d,\"monto\":1200.0,\"tasaInteresAnual\":12.0,\"plazoMeses\":6}",
                idCuentaSoles1);

        mockMvc.perform(post("/api/operaciones/prestamos/solicitar")
                .header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exito").value(true));
    }
}
