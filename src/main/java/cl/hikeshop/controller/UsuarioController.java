package cl.hikeshop.controller;

import cl.hikeshop.dto.UsuarioRequest;
import cl.hikeshop.model.Rol;
import cl.hikeshop.model.Usuario;
import cl.hikeshop.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "CRUD de usuarios: solo ADMINISTRADOR")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Lista todos los usuarios")
    public List<Usuario> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un usuario")
    public Usuario obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un usuario con el rol indicado")
    public Usuario crear(@Valid @RequestBody UsuarioRequest datos) {
        return usuarioService.crear(datos, datos.rol() == null ? Rol.CLIENTE : datos.rol());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza datos, rol y estado (activo/inactivo). La contraseña es opcional")
    public Usuario actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest datos,
                              @AuthenticationPrincipal Jwt sesion) {
        return usuarioService.actualizar(id, datos, Long.valueOf(sesion.getSubject()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un usuario sin compras")
    public void eliminar(@PathVariable Long id, @AuthenticationPrincipal Jwt sesion) {
        usuarioService.eliminar(id, Long.valueOf(sesion.getSubject()));
    }
}
