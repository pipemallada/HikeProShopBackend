package cl.hikeshop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BoletaRequest(
        @NotEmpty(message = "El carrito esta vacio.") List<@Valid Item> items,
        String cupon) {

    public record Item(
            @NotNull(message = "Falta el producto.") Long productoId,
            @NotNull @Min(value = 1, message = "La cantidad minima es 1.") Integer cantidad) {
    }
}
