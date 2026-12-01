package cl.duoc.sonidovivo.service;

import cl.duoc.sonidovivo.dto.DetallePedidoRequest;
import cl.duoc.sonidovivo.dto.PedidoRequest;
import cl.duoc.sonidovivo.dto.PedidoResponse;
import cl.duoc.sonidovivo.model.DetallePedido;
import cl.duoc.sonidovivo.model.Pedido;
import cl.duoc.sonidovivo.model.Producto;
import cl.duoc.sonidovivo.model.Usuario;
import cl.duoc.sonidovivo.repository.PedidoRepository;
import cl.duoc.sonidovivo.repository.ProductoRepository;
import cl.duoc.sonidovivo.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Capa de Servicios para la gestión transaccional de Pedidos.
 * Valida stock, calcula totales y descuento Duoc UC en el servidor, y persiste en MySQL.
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Crea y persiste un pedido para el usuario autenticado, descontando el stock de cada producto.
     */
    @Transactional
    public PedidoResponse crearPedido(String emailUsuario, PedidoRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado."
                ));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFechaCreacion(LocalDateTime.now());
        pedido.setEstado("CONFIRMADO");

        int subtotalGeneral = 0;

        for (DetallePedidoRequest itemReq : request.getItems()) {
            Producto producto = productoRepository.findById(itemReq.getProductoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Producto con ID " + itemReq.getProductoId() + " no encontrado."
                    ));

            int stockActual = producto.getStock() != null ? producto.getStock() : 0;
            if (stockActual < itemReq.getCantidad()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Stock insuficiente para '" + producto.getNombre() + "'. Disponible: " + stockActual
                );
            }

            producto.setStock(stockActual - itemReq.getCantidad());
            productoRepository.save(producto);

            int itemSubtotal = producto.getPrecio() * itemReq.getCantidad();
            subtotalGeneral += itemSubtotal;

            DetallePedido detalle = new DetallePedido();
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(itemReq.getCantidad());
            detalle.setSubtotal(itemSubtotal);

            pedido.addDetalle(detalle);
        }

        boolean aplicaDuoc = Boolean.TRUE.equals(usuario.getEsDuoc());
        int montoDescuento = aplicaDuoc ? Math.round(subtotalGeneral * 0.20f) : 0;
        int totalFinal = subtotalGeneral - montoDescuento;

        pedido.setSubtotal(subtotalGeneral);
        pedido.setDescuentoAplicado(aplicaDuoc);
        pedido.setDescuentoDuoc(montoDescuento);
        pedido.setTotal(totalFinal);

        Pedido guardado = pedidoRepository.save(pedido);
        return PedidoResponse.fromEntity(guardado);
    }

    /**
     * Retorna el historial de pedidos del usuario autenticado.
     */
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarMisPedidos(String emailUsuario) {
        return pedidoRepository.findByUsuarioEmailOrderByFechaCreacionDesc(emailUsuario)
                .stream()
                .map(PedidoResponse::fromEntity)
                .toList();
    }

    /**
     * Retorna todos los pedidos registrados en el sistema (uso exclusivo de Administrador).
     */
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaCreacionDesc()
                .stream()
                .map(PedidoResponse::fromEntity)
                .toList();
    }
}
