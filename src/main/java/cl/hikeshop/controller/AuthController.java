package cl.hikeshop.controller;

import cl.hikeshop.dto.LoginRequest;
import cl.hikeshop.dto.RefreshRequest;
import cl.hikeshop.dto.SesionResponse;
import cl.hikeshop.dto.UsuarioRequest;
import cl.hikeshop.model.Usuario;
import cl.hikeshop.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Login, registro y renovacion de tokens (publico)")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Inicia sesion y entrega accessToken + refreshToken")
    public SesionResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un nuevo cliente")
    public Usuario registrar(@Valid @RequestBody UsuarioRequest datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva los tokens usando el refreshToken")
    public SesionResponse renovar(@Valid @RequestBody RefreshRequest datos) {
        return authService.renovar(datos.refreshToken());
    }
}
