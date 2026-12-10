package tn.esprit.autoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.domain.enums.StatutReservation;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class VehiculeReleaseScheduler {

    private final IVehiculeRepository vehiculeRepository;
    private final IReservationRepository reservationRepository;

    @Scheduled(cron = "${autoloc.scheduler.vehicules-cron:0 0 1 * * *}")
    @Transactional
    public void libererVehicules() {

        LocalDate aujourdhui = LocalDate.now();

        var vehicules = vehiculeRepository
                .trouverVehiculesAReleaser(aujourdhui);

        for (var vehicule : vehicules) {

            vehicule.setStatut(StatutVehicule.DISPONIBLE);
            vehiculeRepository.save(vehicule);

            var reservations = reservationRepository
                    .findByVehicule_IdVehiculeAndStatutNot(
                            vehicule.getIdVehicule(),
                            StatutReservation.ANNULEE);

            for (var r : reservations) {
                if (r.getStatut() == StatutReservation.CONFIRMEE
                        && r.getDateFin().isBefore(aujourdhui)) {

                    r.setStatut(StatutReservation.TERMINEE);
                    reservationRepository.save(r);

                    log.info("[SCHEDULER] Reservation #{} terminee",
                            r.getIdReservation());
                }
            }

            log.info("[SCHEDULER] Vehicule {} libere",
                    vehicule.getImmatriculation());
        }

        log.info("[SCHEDULER] {} vehicule(s) libere(s)",
                vehicules.size());
    }
}
