package cl.hikeshop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank(message = "El codigo es obligatorio.")
        @Size(min = 3, max = 20, message = "El codigo debe tener entre 3 y 20 caracteres.")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
        String nombre,

        @NotNull(message = "La categoria es obligatoria.")
        Long categoriaId,

        @NotBlank(message = "El tipo de producto es obligatorio.")
        @Size(max = 50, message = "El tipo no puede superar los 50 caracteres.")
        String tipo,

        @Size(max = 500, message = "La descripcion no puede superar los 500 caracteres.")
        String descripcion,

        @NotNull(message = "El precio es obligatorio.")
        @Min(value = 0, message = "El precio no puede ser negativo.")
        Integer precio,

        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        Integer stock,

        @Min(value = 0, message = "El stock critico no puede ser negativo.")
        Integer stockCritico,

        @Size(max = 500, message = "La URL de la imagen no puede superar los 500 caracteres.")
        String imagen) {
}
