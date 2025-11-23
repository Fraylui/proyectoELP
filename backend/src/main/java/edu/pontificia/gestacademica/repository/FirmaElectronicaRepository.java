package edu.pontificia.gestacademica.repository;

import edu.pontificia.gestacademica.model.FirmaElectronica;
import edu.pontificia.gestacademica.model.Documento;
import edu.pontificia.gestacademica.model.Docente;
import edu.pontificia.gestacademica.model.DocumentoDestinatario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FirmaElectronicaRepository extends JpaRepository<FirmaElectronica, Long> {
    Optional<FirmaElectronica> findByDocumentoAndDocente(Documento documento, Docente docente);
    Optional<FirmaElectronica> findByDocumentoDestinatario(DocumentoDestinatario documentoDestinatario);
    List<FirmaElectronica> findByDocumento(Documento documento);
    List<FirmaElectronica> findByDocente(Docente docente);
    List<FirmaElectronica> findByEstado(FirmaElectronica.EstadoFirma estado);
}







