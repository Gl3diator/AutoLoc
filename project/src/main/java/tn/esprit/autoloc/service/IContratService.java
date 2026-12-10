package tn.esprit.autoloc.service;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;


import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDTO;
import java.util.List;

public interface IContratService {
    ContratDTO creer(ContratDTO dto);
    ContratDTO obtenirParId(Long id);
    List<ContratDTO> listerToutes();
    ContratDTO modifier(Long id, ContratDTO dto);

    Contrat create(Contrat contrat);

    Contrat findById(Long id);

    List<Contrat> findAll();

    Contrat update(Long id, Contrat contrat);

    void deleteById(Long id);

    long count();
    boolean existsById(Long id);

    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

}
