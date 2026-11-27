package cl.hikeshop.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @ManyToOne(optional = false)
    private Categoria categoria;

    @Column(nullable = false, length = 50)
    private String tipo;

    @Column(length = 500)
    private String descripcion;

    // Pesos chilenos, sin decimales. Precio 0 = producto gratis
    @Column(nullable = false)
    private Integer precio;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    private Integer stockCritico;

    // URL de la imagen o ruta dentro de public/ del frontend
    @Column(length = 500)
    private String imagen;
}
