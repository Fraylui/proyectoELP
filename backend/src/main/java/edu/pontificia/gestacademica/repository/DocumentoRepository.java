package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Documento;
import edu.pontificia.gestacademica.model.Docente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    List<Documento> findByEnviadoPorId(Long usuarioId);
    List<Documento> findByEstado(Documento.EstadoDocumento estado);
    
    @Query("SELECT DISTINCT d FROM Documento d JOIN d.destinatarios dest WHERE dest.docente = :docente")
    List<Documento> findByDestinatario(@Param("docente") Docente docente);
}












