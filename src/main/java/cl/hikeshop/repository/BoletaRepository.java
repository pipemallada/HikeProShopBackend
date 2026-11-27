package cl.hikeshop.repository;

import cl.hikeshop.model.Boleta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    List<Boleta> findAllByOrderByFechaDesc();

    boolean existsByUsuarioId(Long usuarioId);
}
