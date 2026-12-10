package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

public interface IVehiculeService {
    VehiculeDTO creer(VehiculeDTO dto);
    VehiculeDTO obtenirParId(Long id);
    List<VehiculeDTO> listerToutes();
    VehiculeDTO modifier(Long id, VehiculeDTO dto);

    Vehicule create(Vehicule entity);
    Vehicule findById(Long id);
    List<Vehicule> findAll();
    Vehicule update(Long id, Vehicule entity);
    void affecterVehiculeAAgence(Long vehiculeId, Long agenceId);
    void desaffecterVehiculeDeAgence(Long vehiculeId);
    void deleteById(Long id);

    long count();
    boolean existsById(Long id);
}
