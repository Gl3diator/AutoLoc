package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Employe;


import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.enums.*;

public interface IEmployeRepository
        extends JpaRepository<Employe, Long> {

    List<Employe> findByAgenceNom(String nomAgence);
    List<Employe> findByAgence_IdAgenceAndRole(Long agenceId, RoleEmploye role);
    List<Employe> findByNomContaining(String nom);
}
