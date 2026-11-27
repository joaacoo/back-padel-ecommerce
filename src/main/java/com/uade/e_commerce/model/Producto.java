package com.uade.e_commerce.model;

import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID autoincremental en DB
    private Long id;

    private String nombre; // Paleta addidas
    private String descripcion; // Paleta de control ideal para jugadores principiantes
    private BigDecimal precio; // 200000
    private Integer stock; // 15
    private String categoria; // Paletas
    private String imagenUrl; // URL de la foto del producto

    @Column(nullable = false, columnDefinition = "boolean default true")
    private Boolean activo = true;

    // Nullable para conservar los productos anteriores, que no tenían dueño
    // registrado.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrador_id")
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Usuario administrador;
}
