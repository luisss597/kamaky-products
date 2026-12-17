package com.kamaky.service;

import com.kamaky.domain.DetallePedido;
import com.kamaky.domain.EstadoPedido;
import com.kamaky.domain.ItemCarrito;
import com.kamaky.domain.Pedido;
import com.kamaky.domain.Producto;
import com.kamaky.domain.Usuario;
import com.kamaky.repository.DetallePedidoRepository;
import com.kamaky.repository.PedidoRepository;
import com.kamaky.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//Lógica del carrito de compras (HU-004 a HU-008)
//Los mensajes de las excepciones son claves de messages.properties
@Service
@RequiredArgsConstructor
public class CarritoService {

    private static final String ATRIBUTO_CARRITO = "carrito";

    //Cantidad máxima de un mismo producto por pedido
    public static final int CANTIDAD_MAXIMA = 20;

    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    // --- 1. Gestión de la sesión ---
    public List<ItemCarrito> obtenerCarrito(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute(ATRIBUTO_CARRITO);
        if (carrito == null) {
            carrito = new ArrayList<>();
        }
        return carrito;
    }

    public void guardarCarrito(HttpSession session, List<ItemCarrito> carrito) {
        session.setAttribute(ATRIBUTO_CARRITO, carrito);
    }

    public void limpiarCarrito(HttpSession session) {
        session.removeAttribute(ATRIBUTO_CARRITO);
    }

    // --- 2. Operaciones sobre el carrito ---
    //HU-004: agrega una unidad del producto; si ya estaba en el carrito, suma una más
    public void agregarProducto(List<ItemCarrito> carrito, Integer idProducto) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("carrito.error.noExiste"));

        if (!producto.isDisponible()) {
            throw new IllegalArgumentException("carrito.error.noDisponible");
        }

        ItemCarrito item = buscarItem(carrito, idProducto);
        if (item != null) {
            int nuevaCantidad = item.getCantidad() + 1;
            if (nuevaCantidad > CANTIDAD_MAXIMA) {
                throw new IllegalArgumentException("carrito.error.cantidad");
            }
            item.setCantidad(nuevaCantidad);
        } else {
            carrito.add(new ItemCarrito(producto, 1));
        }
    }

    public ItemCarrito buscarItem(List<ItemCarrito> carrito, Integer idProducto) {
        if (carrito == null) {
            return null;
        }
        return carrito.stream()
                .filter(item -> item.getProducto().getIdProducto().equals(idProducto))
                .findFirst()
                .orElse(null);
    }

    //HU-006: elimina el producto del carrito
    public void eliminarItem(List<ItemCarrito> carrito, Integer idProducto) {
        carrito.removeIf(item -> item.getProducto().getIdProducto().equals(idProducto));
    }

    //HU-005: cambia la cantidad; si es 0 o menos, el producto sale del carrito
    public void actualizarCantidad(List<ItemCarrito> carrito, Integer idProducto, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(carrito, idProducto);
            return;
        }
        if (nuevaCantidad > CANTIDAD_MAXIMA) {
            throw new IllegalArgumentException("carrito.error.cantidad");
        }
        ItemCarrito item = buscarItem(carrito, idProducto);
        if (item == null) {
            throw new IllegalArgumentException("carrito.error.noEnCarrito");
        }
        item.setCantidad(nuevaCantidad);
    }

    // --- 3. Cálculos (HU-007) ---
    public int contarUnidades(List<ItemCarrito> carrito) {
        if (carrito == null || carrito.isEmpty()) {
            return 0;
        }
        return carrito.stream()
                .mapToInt(ItemCarrito::getCantidad)
                .sum();
    }

    public BigDecimal calcularTotal(List<ItemCarrito> carrito) {
        return carrito.stream()
                .map(ItemCarrito::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // --- 4. Registrar el pedido (HU-008) ---
    //Crea el pedido y sus detalles en una sola transacción: si algo falla, no se guarda nada
    @Transactional
    public Pedido procesarPedido(List<ItemCarrito> carrito, Usuario usuario) {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("carrito.error.vacio");
        }

        //Se vuelve a revisar en la base de datos que cada producto siga disponible
        for (ItemCarrito item : carrito) {
            Producto producto = productoRepository.findById(item.getProducto().getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException("carrito.error.noExiste"));
            if (!producto.isDisponible()) {
                throw new IllegalArgumentException("carrito.error.noDisponible");
            }
        }

        //1. Crear y guardar el pedido
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.Pendiente);
        pedido.setTotal(calcularTotal(carrito));
        pedido = pedidoRepository.save(pedido);

        //2. Crear y guardar un detalle por cada producto del carrito
        for (ItemCarrito item : carrito) {
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(item.getProducto());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecioHistorico());
            detalle.setSubtotal(item.getSubtotal());
            detallePedidoRepository.save(detalle);
        }

        //3. El controlador se encarga de limpiar el carrito
        return pedido;
    }
}
