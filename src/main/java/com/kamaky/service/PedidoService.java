package com.kamaky.service;

import com.kamaky.domain.EstadoPedido;
import com.kamaky.domain.Pedido;
import com.kamaky.repository.PedidoRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//Consulta y seguimiento de pedidos (HU-017 y HU-018)
//Los mensajes de las excepciones son claves de messages.properties
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    //HU-017: todos los pedidos, o solo los de un estado si se elige uno en el filtro
    @Transactional(readOnly = true)
    public List<Pedido> getPedidos(EstadoPedido estado) {
        if (estado == null) {
            return pedidoRepository.findAllByOrderByFechaDesc();
        }
        return pedidoRepository.findByEstadoOrderByFechaDesc(estado);
    }

    //Seguimiento: pedidos del usuario que inició sesión
    @Transactional(readOnly = true)
    public List<Pedido> getPedidosUsuario(String correo) {
        return pedidoRepository.findByUsuarioCorreoOrderByFechaDesc(correo);
    }

    //Pedido con sus detalles y productos ya cargados
    @Transactional(readOnly = true)
    public Optional<Pedido> getPedidoConDetalle(Integer idPedido) {
        return pedidoRepository.findByIdPedidoConDetalle(idPedido);
    }

    //HU-018: el administrador cambia el estado del pedido
    @Transactional
    public void actualizarEstado(Integer idPedido, EstadoPedido estado) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("pedido.error.noExiste"));

        //Un pedido entregado o cancelado ya no cambia de estado
        if (pedido.getEstado() == EstadoPedido.Entregado
                || pedido.getEstado() == EstadoPedido.Cancelado) {
            throw new IllegalArgumentException("pedido.error.cerrado");
        }

        pedido.setEstado(estado);
        pedidoRepository.save(pedido);
    }
}
