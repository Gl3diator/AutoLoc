package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDTO;

public interface IEquipementService {
    EquipementDTO creer(EquipementDTO dto);
    EquipementDTO obtenirParId(Long id);
    List<EquipementDTO> listerToutes();
    EquipementDTO modifier(Long id, EquipementDTO dto);

    Equipement create(Equipement entity);
    Equipement findById(Long id);
    List<Equipement> findAll();
    Equipement update(Long id, Equipement entity);
    void deleteById(Long id);

    long count();
    boolean existsById(Long id);
}
