package cl.hikeshop.repository;

import cl.hikeshop.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByRun(String run);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByRunAndIdNot(String run, Long id);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);
}
