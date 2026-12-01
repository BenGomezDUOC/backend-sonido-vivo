package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.Pedido;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de salida con el resumen completo de un pedido confirmado en MySQL.
 */
public class PedidoResponse {

    private Long id;
    private String clienteNombre;
    private String clienteEmail;
    private LocalDateTime fechaCreacion;
    private Integer subtotal;
    private Integer descuentoDuoc;
    private Integer total;
    private Boolean descuentoAplicado;
    private String estado;
    private List<DetallePedidoResponse> items;

    public PedidoResponse() {
    }

    public static PedidoResponse fromEntity(Pedido pedido) {
        PedidoResponse dto = new PedidoResponse();
        dto.setId(pedido.getId());
        dto.setClienteNombre(pedido.getUsuario().getNombre());
        dto.setClienteEmail(pedido.getUsuario().getEmail());
        dto.setFechaCreacion(pedido.getFechaCreacion());
        dto.setSubtotal(pedido.getSubtotal());
        dto.setDescuentoDuoc(pedido.getDescuentoDuoc());
        dto.setTotal(pedido.getTotal());
        dto.setDescuentoAplicado(pedido.getDescuentoAplicado());
        dto.setEstado(pedido.getEstado());
        dto.setItems(pedido.getDetalles().stream()
                .map(DetallePedidoResponse::fromEntity)
                .toList());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public void setClienteEmail(String clienteEmail) {
        this.clienteEmail = clienteEmail;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Integer getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Integer subtotal) {
        this.subtotal = subtotal;
    }

    public Integer getDescuentoDuoc() {
        return descuentoDuoc;
    }

    public void setDescuentoDuoc(Integer descuentoDuoc) {
        this.descuentoDuoc = descuentoDuoc;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Boolean getDescuentoAplicado() {
        return descuentoAplicado;
    }

    public void setDescuentoAplicado(Boolean descuentoAplicado) {
        this.descuentoAplicado = descuentoAplicado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<DetallePedidoResponse> getItems() {
        return items;
    }

    public void setItems(List<DetallePedidoResponse> items) {
        this.items = items;
    }
}
