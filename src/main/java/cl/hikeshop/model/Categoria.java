package cl.hikeshop.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    // Se usa en la URL de la tienda: /productos/calzado
    @Column(nullable = false, unique = true, length = 50)
    private String slug;

    @Column(length = 50)
    private String icono;

    @Column(length = 300)
    private String descripcion;

    @Column(length = 200)
    private String resumen;
}
