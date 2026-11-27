package cl.hikeshop.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import cl.hikeshop.dto.LoginRequest;
import cl.hikeshop.dto.SesionResponse;
import cl.hikeshop.dto.UsuarioRequest;
import cl.hikeshop.model.Rol;
import cl.hikeshop.model.Usuario;
import cl.hikeshop.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarios;
    private final UsuarioService usuarioService;
    private final TokenService tokens;
    private final PasswordEncoder encoder;

    public SesionResponse login(LoginRequest datos) {
        Usuario usuario = usuarios.findByCorreoIgnoreCase(datos.correo().trim())
                .filter(u -> encoder.matches(datos.clave(), u.getClave()))
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Correo o contraseña incorrectos. Revisa tus datos."));
        if (!usuario.isActivo()) {
            throw new ResponseStatusException(FORBIDDEN, "Tu cuenta esta desactivada. Contacta al administrador.");
        }
        return tokens.crearSesion(usuario);
    }

    // El registro publico siempre crea un Cliente, aunque se envie otro rol
    public Usuario registrar(UsuarioRequest datos) {
        return usuarioService.crear(datos, Rol.CLIENTE);
    }

    // Entrega tokens nuevos si el refreshToken es valido y el usuario sigue activo
    public SesionResponse renovar(String refreshToken) {
        Jwt jwt;
        try {
            jwt = tokens.leerRefresh(refreshToken);
        } catch (JwtException e) {
            throw new ResponseStatusException(UNAUTHORIZED, "Tu sesion expiro. Inicia sesion de nuevo.");
        }
        Usuario usuario = usuarios.findById(Long.valueOf(jwt.getSubject()))
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Tu sesion ya no es valida. Inicia sesion de nuevo."));
        return tokens.crearSesion(usuario);
    }
}
