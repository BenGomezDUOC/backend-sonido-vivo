package cl.duoc.sonidovivo.repository;

import cl.duoc.sonidovivo.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio JPA para la persistencia de pedidos en MySQL.
 */
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioEmailOrderByFechaCreacionDesc(String email);

    List<Pedido> findAllByOrderByFechaCreacionDesc();
}
