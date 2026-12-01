package cl.duoc.sonidovivo.controller;

import cl.duoc.sonidovivo.dto.DetallePedidoRequest;
import cl.duoc.sonidovivo.dto.PedidoRequest;
import cl.duoc.sonidovivo.model.Producto;
import cl.duoc.sonidovivo.repository.ProductoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    @DisplayName("1. POST /api/pedidos sin autenticación es rechazado (HTTP 403)")
    void testCrearPedidoSinAuthRechazado() throws Exception {
        Producto p = productoRepository.findAll().getFirst();
        PedidoRequest req = new PedidoRequest(List.of(new DetallePedidoRequest(p.getId(), 1)));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alumno@duocuc.cl", roles = "CLIENTE")
    @DisplayName("2. POST /api/pedidos autenticado como alumno Duoc UC persiste orden y aplica 20% descuento")
    void testCrearPedidoConBeneficioDuoc() throws Exception {
        Producto p = productoRepository.findAll().stream()
                .filter(prod -> prod.getStock() != null && prod.getStock() >= 2)
                .findFirst()
                .orElseThrow();

        int precioEsperado = p.getPrecio();
        int descuentoEsperado = Math.round(precioEsperado * 0.20f);
        int totalEsperado = precioEsperado - descuentoEsperado;

        PedidoRequest req = new PedidoRequest(List.of(new DetallePedidoRequest(p.getId(), 1)));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.clienteEmail", is("alumno@duocuc.cl")))
                .andExpect(jsonPath("$.descuentoAplicado", is(true)))
                .andExpect(jsonPath("$.subtotal", is(precioEsperado)))
                .andExpect(jsonPath("$.total", is(totalEsperado)))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    @WithMockUser(username = "alumno@duocuc.cl", roles = "CLIENTE")
    @DisplayName("3. GET /api/pedidos (listar todos) es denegado a ROLE_CLIENTE con HTTP 403")
    void testListarTodosLosPedidosDenegadoACliente() throws Exception {
        mockMvc.perform(get("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@sonidovivo.cl", roles = "ADMIN")
    @DisplayName("4. GET /api/pedidos es accesible para ROLE_ADMIN")
    void testListarTodosLosPedidosAdmin() throws Exception {
        mockMvc.perform(get("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }
}
