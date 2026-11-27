package cl.hikeshop.controller;

import cl.hikeshop.model.Categoria;
import cl.hikeshop.repository.CategoriaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "Categorias de la tienda (publico)")
public class CategoriaController {

    private final CategoriaRepository categorias;

    @GetMapping
    @Operation(summary = "Lista las categorias")
    public List<Categoria> listar() {
        return categorias.findAll();
    }
}
