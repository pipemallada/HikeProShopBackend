package cl.hikeshop.config;

import cl.hikeshop.model.Categoria;
import cl.hikeshop.model.Producto;
import cl.hikeshop.model.Rol;
import cl.hikeshop.model.Usuario;
import cl.hikeshop.repository.CategoriaRepository;
import cl.hikeshop.repository.ProductoRepository;
import cl.hikeshop.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Carga el catalogo y los usuarios de prueba la primera vez que arranca (tablas vacias)
@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final ObjectMapper json;

    record Catalogo(List<Categoria> categorias, List<ProductoInicial> productos) {
    }

    record ProductoInicial(String codigo, String nombre, String categoria, String tipo, String descripcion,
                           Integer precio, Integer stock, Integer stockCritico, String imagen) {
    }

    @Override
    public void run(String... args) throws Exception {
        if (categorias.count() == 0) {
            cargarCatalogo();
        }
        if (usuarios.count() == 0) {
            crearUsuario("190110222", "Luis Felipe", "Mallada", "pipemallada@duoc.cl", "Hike2026", Rol.ADMINISTRADOR);
            crearUsuario("111111111", "Victor", "Soto Vera", "vendedor@duoc.cl", "Vende2026", Rol.VENDEDOR);
            crearUsuario("212345679", "Camila", "Rojas Soto", "cliente@gmail.com", "Cliente26", Rol.CLIENTE);
        }
    }

    private void cargarCatalogo() throws Exception {
        Catalogo catalogo;
        try (InputStream archivo = new ClassPathResource("datos-iniciales.json").getInputStream()) {
            catalogo = json.readValue(archivo, Catalogo.class);
        }
        Map<String, Categoria> porNombre = categorias.saveAll(catalogo.categorias()).stream()
                .collect(Collectors.toMap(Categoria::getNombre, Function.identity()));

        productos.saveAll(catalogo.productos().stream().map(datos -> {
            Producto producto = new Producto();
            producto.setCodigo(datos.codigo());
            producto.setNombre(datos.nombre());
            producto.setCategoria(porNombre.get(datos.categoria()));
            producto.setTipo(datos.tipo());
            producto.setDescripcion(datos.descripcion());
            producto.setPrecio(datos.precio());
            producto.setStock(datos.stock());
            producto.setStockCritico(datos.stockCritico());
            producto.setImagen(datos.imagen());
            return producto;
        }).toList());
    }

    private void crearUsuario(String run, String nombre, String apellidos, String correo, String clave, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setClave(encoder.encode(clave));
        usuario.setRol(rol);
        usuario.setRegion("Región Metropolitana");
        usuario.setComuna("Providencia");
        usuario.setDireccion("Av. Providencia 2150");
        usuarios.save(usuario);
    }
}
