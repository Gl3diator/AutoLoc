package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;

public interface IPaiementService {
    PaiementDTO obtenirParId(Long id);
    List<PaiementDTO> listerToutes();
    Paiement findById(Long id);
    List<Paiement> findAll();
}
