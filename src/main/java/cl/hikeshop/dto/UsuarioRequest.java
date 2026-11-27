package cl.hikeshop.dto;

import cl.hikeshop.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UsuarioRequest(
        @NotBlank(message = "El RUN es obligatorio.")
        @Pattern(regexp = "^\\d{6,8}[\\dkK]$", message = "Escribe el RUN sin puntos ni guion. Ejemplo: 21456789K")
        String run,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres.")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres.")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio.")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
        @Pattern(regexp = "(?i)^[^@\\s]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$",
                message = "Solo se aceptan correos @duoc.cl, @profesor.duoc.cl o @gmail.com")
        String correo,

        // Obligatoria al crear; al editar, si viene vacia se mantiene la actual
        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres.")
        String clave,

        LocalDate fechaNacimiento,

        // Solo lo usa el administrador. En el registro publico siempre es CLIENTE
        Rol rol,

        Boolean activo,

        @NotBlank(message = "La region es obligatoria.")
        @Size(max = 100)
        String region,

        @NotBlank(message = "La comuna es obligatoria.")
        @Size(max = 100)
        String comuna,

        @NotBlank(message = "La direccion es obligatoria.")
        @Size(max = 300, message = "La direccion no puede superar los 300 caracteres.")
        String direccion) {
}
