package tn.esprit.autoloc.service;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;


import java.util.List;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDTO;

public interface IEmployeService {
    EmployeDTO creer(EmployeDTO dto);
    EmployeDTO obtenirParId(Long id);
    List<EmployeDTO> listerToutes();
    EmployeDTO modifier(Long id, EmployeDTO dto);

    Employe create(Employe entity);
    Employe findById(Long id);
    List<Employe> findAll();
    Employe update(Long id, Employe entity);
    void affecterEmployeAAgence(Long employeId, Long agenceId);
    void desaffecterEmployeDeAgence(Long employeId);
    void deleteById(Long id);

    long count();
    boolean existsById(Long id);

    List<EmployeDTO> parAgence(String nomAgence);

}
