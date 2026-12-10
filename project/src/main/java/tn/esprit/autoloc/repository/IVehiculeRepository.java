package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;


import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.enums.*;

public interface IVehiculeRepository
        extends JpaRepository<Vehicule, Long> {

    List<Vehicule> findByAgenceVille(String ville);
    List<Vehicule> findByStatutAndAgence_IdAgence(StatutVehicule statut, Long agenceId);
    Page<Vehicule> findByStatut(StatutVehicule statut, Pageable pageable);
    List<Vehicule> findByAgence_VilleAndCategorie(String ville, CategorieVehicule categorie);
    boolean existsByIdVehiculeAndStatut(Long vehiculeId, StatutVehicule statut);
    long countByStatut(StatutVehicule statut);
    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);
    List<Vehicule> findAllByOrderByTarifJournalierAsc();

    @Query("""
        SELECT v FROM Vehicule v
        WHERE v.agence.ville = :ville
        AND v.categorie = :categorie
        AND v.statut = tn.esprit.autoloc.domain.enums.StatutVehicule.DISPONIBLE
        AND NOT EXISTS (
            SELECT r FROM Reservation r
            WHERE r.vehicule = v
            AND r.statut IN (
                tn.esprit.autoloc.domain.enums.StatutReservation.EN_ATTENTE,
                tn.esprit.autoloc.domain.enums.StatutReservation.CONFIRMEE
            )
            AND r.dateDebut <= :dateFin
            AND r.dateFin >= :dateDebut
        )
        """)
    List<Vehicule> rechercherVehiculesDisponibles(
        @Param("ville") String ville,
        @Param("categorie") CategorieVehicule categorie,
        @Param("dateDebut") LocalDate dateDebut,
        @Param("dateFin") LocalDate dateFin);

    @Query("""
        SELECT DISTINCT v FROM Vehicule v
        JOIN v.reservations r
        WHERE v.statut = tn.esprit.autoloc.domain.enums.StatutVehicule.LOUE
        AND r.statut = tn.esprit.autoloc.domain.enums.StatutReservation.CONFIRMEE
        AND r.dateFin <= :aujourdhui
        AND NOT EXISTS (
            SELECT active FROM Reservation active
            WHERE active.vehicule = v
            AND active.statut = tn.esprit.autoloc.domain.enums.StatutReservation.CONFIRMEE
            AND active.dateDebut <= :aujourdhui
            AND active.dateFin > :aujourdhui
        )
        """)
    List<Vehicule> trouverVehiculesAReleaser(
        @Param("aujourdhui") LocalDate aujourdhui);
}
