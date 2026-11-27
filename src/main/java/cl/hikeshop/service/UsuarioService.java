package cl.hikeshop.service;

import static org.springframework.http.HttpStatus.*;

import cl.hikeshop.dto.UsuarioRequest;
import cl.hikeshop.model.Rol;
import cl.hikeshop.model.Usuario;
import cl.hikeshop.repository.BoletaRepository;
import cl.hikeshop.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final BoletaRepository boletas;
    private final PasswordEncoder encoder;

    public List<Usuario> listar() {
        return usuarios.findAll();
    }

    public Usuario obtener(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Usuario no encontrado."));
    }

    public Usuario crear(UsuarioRequest datos, Rol rol) {
        if (datos.clave() == null || datos.clave().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "La contraseña es obligatoria.");
        }
        validarRun(datos.run());
        if (usuarios.existsByRun(datos.run().toUpperCase())) {
            throw new ResponseStatusException(CONFLICT, "Ya existe un usuario con ese RUN.");
        }
        if (usuarios.existsByCorreoIgnoreCase(datos.correo().trim())) {
            throw new ResponseStatusException(CONFLICT, "Ya existe un usuario con ese correo.");
        }
        Usuario usuario = new Usuario();
        copiarDatos(datos, usuario);
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuarios.save(usuario);
    }

    // idSesion: el administrador que hace el cambio (no puede quitarse permisos a si mismo)
    public Usuario actualizar(Long id, UsuarioRequest datos, Long idSesion) {
        Usuario usuario = obtener(id);
        validarRun(datos.run());
        if (usuarios.existsByRunAndIdNot(datos.run().toUpperCase(), id)) {
            throw new ResponseStatusException(CONFLICT, "Ya existe otro usuario con ese RUN.");
        }
        if (usuarios.existsByCorreoIgnoreCaseAndIdNot(datos.correo().trim(), id)) {
            throw new ResponseStatusException(CONFLICT, "Ya existe otro usuario con ese correo.");
        }
        boolean esSuCuenta = id.equals(idSesion);
        if (esSuCuenta && ((datos.rol() != null && datos.rol() != Rol.ADMINISTRADOR) || Boolean.FALSE.equals(datos.activo()))) {
            throw new ResponseStatusException(BAD_REQUEST, "No puedes quitarte el rol de administrador ni desactivar tu propia cuenta.");
        }
        copiarDatos(datos, usuario);
        if (datos.rol() != null) usuario.setRol(datos.rol());
        if (datos.activo() != null) usuario.setActivo(datos.activo());
        return usuarios.save(usuario);
    }

    public void eliminar(Long id, Long idSesion) {
        if (id.equals(idSesion)) {
            throw new ResponseStatusException(BAD_REQUEST, "No puedes eliminar tu propia cuenta mientras la estas usando.");
        }
        Usuario usuario = obtener(id);
        if (boletas.existsByUsuarioId(id)) {
            throw new ResponseStatusException(CONFLICT, "El usuario tiene compras registradas: desactivalo en vez de eliminarlo.");
        }
        usuarios.delete(usuario);
    }

    private void copiarDatos(UsuarioRequest datos, Usuario usuario) {
        usuario.setRun(datos.run().trim().toUpperCase());
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setCorreo(datos.correo().trim());
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        usuario.setRegion(datos.region());
        usuario.setComuna(datos.comuna());
        usuario.setDireccion(datos.direccion().trim());
        if (datos.clave() != null && !datos.clave().isBlank()) {
            usuario.setClave(encoder.encode(datos.clave()));
        }
    }

    private static void validarRun(String run) {
        if (!runEsValido(run)) {
            throw new ResponseStatusException(BAD_REQUEST, "El RUN no es valido, revisa el digito verificador.");
        }
    }

    // RUN chileno sin puntos ni guion: el ultimo caracter es el digito verificador (modulo 11)
    static boolean runEsValido(String run) {
        String limpio = run.trim().toUpperCase();
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        int suma = 0;
        int multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplo;
            multiplo = multiplo == 7 ? 2 : multiplo + 1;
        }
        int resto = 11 - (suma % 11);
        String esperado = resto == 11 ? "0" : resto == 10 ? "K" : String.valueOf(resto);
        return limpio.endsWith(esperado);
    }
}
