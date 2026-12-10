package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.scheduler.ContratEcheanceScheduler;
import tn.esprit.autoloc.scheduler.VehiculeReleaseScheduler;

@RestController
@RequestMapping("/test/scheduler")
@RequiredArgsConstructor
@Profile("dev")
public class SchedulerTestController {

    private final ContratEcheanceScheduler contratScheduler;
    private final VehiculeReleaseScheduler vehiculeScheduler;

    @PostMapping("/contrats-echeance")
    public ResponseEntity<String> testerEcheances() {
        contratScheduler.alerterContratsAEcheance();
        return ResponseEntity.ok(
                "Traitement execute. Verifier les logs.");
    }

    @PostMapping("/liberation-vehicules")
    public ResponseEntity<String> testerLiberation() {
        vehiculeScheduler.libererVehicules();
        return ResponseEntity.ok(
                "Traitement execute. Verifier les logs.");
    }
}
