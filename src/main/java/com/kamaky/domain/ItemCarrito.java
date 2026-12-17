package com.kamaky.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//Producto que el cliente tiene en el carrito (se guarda en la sesión, no en la base de datos)
@Getter
@Setter
@NoArgsConstructor
public class ItemCarrito implements Serializable {

    private static final long serialVersionUID = 1L;

    private Producto producto;
    private Integer cantidad;

    //Precio del producto en el momento en que se agregó al carrito
    private BigDecimal precioHistorico;

    public ItemCarrito(Producto producto, Integer cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioHistorico = producto.getPrecio();
    }

    //Precio por la cantidad del producto
    public BigDecimal getSubtotal() {
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }
}
