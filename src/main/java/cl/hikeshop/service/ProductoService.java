package cl.hikeshop.service;

import static org.springframework.http.HttpStatus.*;

import cl.hikeshop.dto.ProductoRequest;
import cl.hikeshop.model.Categoria;
import cl.hikeshop.model.Producto;
import cl.hikeshop.repository.CategoriaRepository;
import cl.hikeshop.repository.DetalleBoletaRepository;
import cl.hikeshop.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final DetalleBoletaRepository detalles;

    public List<Producto> listar() {
        return productos.findAll();
    }

    public Producto obtener(Long id) {
        return productos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Producto no encontrado."));
    }

    public Producto crear(ProductoRequest datos) {
        if (productos.existsByCodigoIgnoreCase(datos.codigo().trim())) {
            throw new ResponseStatusException(CONFLICT, "Ya existe un producto con ese codigo.");
        }
        Producto producto = new Producto();
        copiarDatos(datos, producto);
        return productos.save(producto);
    }

    public Producto actualizar(Long id, ProductoRequest datos) {
        Producto producto = obtener(id);
        if (productos.existsByCodigoIgnoreCaseAndIdNot(datos.codigo().trim(), id)) {
            throw new ResponseStatusException(CONFLICT, "Ya existe otro producto con ese codigo.");
        }
        copiarDatos(datos, producto);
        return productos.save(producto);
    }

    public void eliminar(Long id) {
        Producto producto = obtener(id);
        if (detalles.existsByProductoId(id)) {
            throw new ResponseStatusException(CONFLICT, "El producto aparece en boletas emitidas y no se puede eliminar. Deja su stock en 0.");
        }
        productos.delete(producto);
    }

    private void copiarDatos(ProductoRequest datos, Producto producto) {
        Categoria categoria = categorias.findById(datos.categoriaId())
                .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "La categoria no existe."));
        producto.setCodigo(datos.codigo().trim().toUpperCase());
        producto.setNombre(datos.nombre().trim());
        producto.setCategoria(categoria);
        producto.setTipo(datos.tipo().trim());
        producto.setDescripcion(datos.descripcion() == null ? "" : datos.descripcion().trim());
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
        producto.setStockCritico(datos.stockCritico() == null ? 0 : datos.stockCritico());
        producto.setImagen(datos.imagen() == null ? "" : datos.imagen().trim());
    }
}
