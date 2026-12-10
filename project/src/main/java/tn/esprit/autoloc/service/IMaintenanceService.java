package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;

public interface IMaintenanceService {
    MaintenanceDTO creer(MaintenanceDTO dto);
    MaintenanceDTO obtenirParId(Long id);
    List<MaintenanceDTO> listerToutes();
    MaintenanceDTO modifier(Long id, MaintenanceDTO dto);

    Maintenance create(Maintenance entity);
    Maintenance findById(Long id);
    List<Maintenance> findAll();
    Maintenance update(Long id, Maintenance entity);
    void deleteById(Long id);

    long count();
    boolean existsById(Long id);
}
