package es.albertocll.luzverde.plan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {

    Optional<Suscripcion> findByUsuarioId(Long usuarioId);

    Optional<Suscripcion> findByTokenCompra(String tokenCompra);

    void deleteByUsuarioId(Long usuarioId);
}
