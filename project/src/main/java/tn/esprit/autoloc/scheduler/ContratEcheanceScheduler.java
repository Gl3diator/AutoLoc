package tn.esprit.autoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.config.AgenceGlobalConfig;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class ContratEcheanceScheduler {

    private final IContratRepository contratRepository;

    @Scheduled(cron = "${autoloc.scheduler.contrats-cron:0 0 7 * * *}")
    @Transactional(readOnly = true)
    public void alerterContratsAEcheance() {

        int seuilHeures = AgenceGlobalConfig.getInstance()
                .getSeuilAlerteEcheanceHeures();

        LocalDate aujourdhui = LocalDate.now();

        LocalDate dateLimite = aujourdhui.plusDays(
                Math.max(seuilHeures / 24, 1));

        var contrats = contratRepository
                .trouverContratsAEcheanceProche(
                        aujourdhui, dateLimite);

        contrats.forEach(c -> log.warn(
                "[ALERTE ECHEANCE] Contrat #{} - reservation #{} - seuil {}h",
                c.getIdContrat(),
                c.getReservation().getIdReservation(),
                seuilHeures));

        log.info("[SCHEDULER] {} contrat(s) detecte(s)",
                contrats.size());
    }
}
