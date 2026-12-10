package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Paiement;


import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.enums.*;

public interface IPaiementRepository
        extends JpaRepository<Paiement, Long> {

    List<Paiement> findByContrat_IdContrat(Long contratId);
    List<Paiement> findByDatePaiementBetween(LocalDate debut, LocalDate fin);
}
