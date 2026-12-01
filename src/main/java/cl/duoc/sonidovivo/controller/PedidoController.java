package cl.duoc.sonidovivo.controller;

import cl.duoc.sonidovivo.dto.PedidoRequest;
import cl.duoc.sonidovivo.dto.PedidoResponse;
import cl.duoc.sonidovivo.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

/**
 * Controlador REST para la gestión y persistencia de Pedidos en Tienda Sonido Vivo.
 */
@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "http://localhost:5173")
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Pedidos", description = "Creación y consulta de órdenes de compra persistidas en MySQL")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear pedido", description = "Registra un pedido en MySQL para el usuario autenticado, valida y descuenta stock y aplica beneficio Duoc UC.")
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest request, Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión para confirmar un pedido.");
        }
        return pedidoService.crearPedido(principal.getName(), request);
    }

    @GetMapping("/mis-pedidos")
    @Operation(summary = "Mis pedidos", description = "Retorna el historial de pedidos del usuario autenticado.")
    public List<PedidoResponse> misPedidos(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no autenticada.");
        }
        return pedidoService.listarMisPedidos(principal.getName());
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos", description = "Retorna todas las órdenes registradas en el sistema (solo ROLE_ADMIN).")
    public List<PedidoResponse> listarTodos() {
        return pedidoService.listarTodos();
    }
}
