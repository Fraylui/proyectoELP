package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Notificacion;
import edu.pontificia.gestacademica.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByDestinatario(Usuario destinatario);
    List<Notificacion> findByDestinatarioAndLeido(Usuario destinatario, Boolean leido);
    List<Notificacion> findByDestinatarioAndFechaEnvioAfter(Usuario destinatario, LocalDateTime fecha);
    Long countByDestinatarioAndLeido(Usuario destinatario, Boolean leido);
}












