package cl.hikeshop.service;

import static org.springframework.http.HttpStatus.*;

import cl.hikeshop.dto.BoletaRequest;
import cl.hikeshop.dto.Cupon;
import cl.hikeshop.model.Boleta;
import cl.hikeshop.model.DetalleBoleta;
import cl.hikeshop.model.Producto;
import cl.hikeshop.model.Usuario;
import cl.hikeshop.repository.BoletaRepository;
import cl.hikeshop.repository.ProductoRepository;
import cl.hikeshop.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BoletaService {

    // Cupones vigentes: codigo -> % de descuento
    private static final Map<String, Integer> CUPONES = Map.of(
            "MALADA33", 33,
            "BLACKFRIDAY", 50,
            "XMAS2026", 44);

    private final BoletaRepository boletas;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public List<Boleta> listar() {
        return boletas.findAllByOrderByFechaDesc();
    }

    public Boleta obtener(Long id) {
        return boletas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Boleta no encontrada."));
    }

    public Cupon buscarCupon(String codigo) {
        String limpio = codigo.trim().toUpperCase();
        Integer descuento = CUPONES.get(limpio);
        if (descuento == null) {
            throw new ResponseStatusException(NOT_FOUND, "El cupon \"" + limpio + "\" no existe.");
        }
        return new Cupon(limpio, descuento);
    }

    // Registra la compra: los precios y el descuento se calculan aqui, no en el navegador.
    // Si algo falla (sin stock, producto inexistente) no se guarda nada (transaccion)
    @Transactional
    public Boleta crear(Long usuarioId, BoletaRequest pedido) {
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Tu sesion ya no es valida."));
        Cupon cupon = pedido.cupon() == null || pedido.cupon().isBlank() ? null : buscarCupon(pedido.cupon());

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setFecha(LocalDateTime.now());

        int subtotal = 0;
        for (BoletaRequest.Item item : pedido.items()) {
            Producto producto = productos.findById(item.productoId())
                    .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "El producto " + item.productoId() + " ya no existe."));
            if (item.cantidad() > producto.getStock()) {
                throw new ResponseStatusException(CONFLICT,
                        "Solo quedan " + producto.getStock() + " unidades de " + producto.getNombre() + ".");
            }
            producto.setStock(producto.getStock() - item.cantidad());

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setBoleta(boleta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio() * item.cantidad());
            boleta.getDetalles().add(detalle);
            subtotal += detalle.getSubtotal();
        }

        int descuento = cupon == null ? 0 : (int) Math.round(subtotal * cupon.descuento() / 100.0);
        boleta.setSubtotal(subtotal);
        boleta.setDescuento(descuento);
        boleta.setTotal(subtotal - descuento);
        boleta.setCupon(cupon == null ? null : cupon.codigo());
        return boletas.save(boleta);
    }
}
