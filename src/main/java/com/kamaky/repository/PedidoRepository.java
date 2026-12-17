package com.kamaky.repository;

import com.kamaky.domain.EstadoPedido;
import com.kamaky.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    //Consulta derivada: todos los pedidos, del más reciente al más antiguo
    List<Pedido> findAllByOrderByFechaDesc();

    //Consulta derivada: pedidos que están en un estado específico (filtro del administrador)
    List<Pedido> findByEstadoOrderByFechaDesc(EstadoPedido estado);

    //Consulta derivada: pedidos de un usuario, buscando por su correo (Mis pedidos)
    List<Pedido> findByUsuarioCorreoOrderByFechaDesc(String correo);

    //Consulta JPQL: carga el pedido con su usuario, sus detalles y los productos de cada detalle
    @Query("SELECT DISTINCT p FROM Pedido p "
            + "LEFT JOIN FETCH p.usuario u "
            + "LEFT JOIN FETCH p.detalles d "
            + "LEFT JOIN FETCH d.producto pr "
            + "WHERE p.idPedido = :idPedido")
    Optional<Pedido> findByIdPedidoConDetalle(@Param("idPedido") Integer idPedido);
}
