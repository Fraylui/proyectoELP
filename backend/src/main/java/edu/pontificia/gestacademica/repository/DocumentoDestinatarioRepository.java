package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.model.Documento;
import edu.pontificia.gestacademica.model.DocumentoDestinatario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentoDestinatarioRepository extends JpaRepository<DocumentoDestinatario, Long> {
    Optional<DocumentoDestinatario> findByDocumentoAndDocente(Documento documento, Docente docente);
    List<DocumentoDestinatario> findByDocente(Docente docente);
    List<DocumentoDestinatario> findByDocumento(Documento documento);
    List<DocumentoDestinatario> findByDocenteAndEstado(Docente docente, DocumentoDestinatario.EstadoDocumento estado);
}












