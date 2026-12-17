package com.kamaky.domain;

//Estados por los que pasa un pedido (seguimiento y HU-018), igual que EstadoFactura en Tienda
//texto: lo que se muestra en pantalla; color: clase de Bootstrap de la etiqueta del estado
public enum EstadoPedido {
    Pendiente("Pendiente", "warning"),
    EnPreparacion("En preparación", "info"),
    Listo("Listo para entregar", "primary"),
    Entregado("Entregado", "success"),
    Cancelado("Cancelado", "secondary");

    private final String texto;
    private final String color;

    EstadoPedido(String texto, String color) {
        this.texto = texto;
        this.color = color;
    }

    public String getTexto() {
        return texto;
    }

    public String getColor() {
        return color;
    }
}
