package tn.esprit.autoloc.service;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;


import java.util.List;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDTO;

public interface IAgenceService {
    AgenceDTO creer(AgenceDTO dto);
    AgenceDTO obtenirParId(Long id);
    List<AgenceDTO> listerToutes();
    AgenceDTO modifier(Long id, AgenceDTO dto);

    Agence create(Agence entity);
    Agence findById(Long id);
    List<Agence> findAll();
    Agence update(Long id, Agence entity);
    void deleteById(Long id);

    long count();
    boolean existsById(Long id);

    List<AgenceDTO> parVille(String ville);

}
