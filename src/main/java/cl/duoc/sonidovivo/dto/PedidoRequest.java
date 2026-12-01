package cl.duoc.sonidovivo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * DTO de entrada para registrar un nuevo pedido desde el carrito de compras.
 */
public class PedidoRequest {

    @NotEmpty(message = "El pedido debe contener al menos un producto")
    @Valid
    private List<DetallePedidoRequest> items;

    public PedidoRequest() {
    }

    public PedidoRequest(List<DetallePedidoRequest> items) {
        this.items = items;
    }

    public List<DetallePedidoRequest> getItems() {
        return items;
    }

    public void setItems(List<DetallePedidoRequest> items) {
        this.items = items;
    }
}
