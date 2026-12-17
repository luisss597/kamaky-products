package com.kamaky.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

//Pedido realizado por un usuario registrado (HU-008, HU-017 y HU-018)
@Getter
@Setter
@Entity
@Table(name = "pedido")
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Integer idPedido;

    //Usuario que inició sesión y realizó el pedido
    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    private LocalDateTime fecha;

    //Se guarda el nombre del estado: Pendiente, EnPreparacion, Listo, Entregado o Cancelado
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(precision = 10, scale = 2)
    private BigDecimal total;

    //Productos que forman el pedido
    @OneToMany(mappedBy = "pedido", fetch = FetchType.LAZY)
    private List<DetallePedido> detalles = new ArrayList<>();
}
