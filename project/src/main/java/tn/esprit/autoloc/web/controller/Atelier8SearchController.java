package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.autoloc.service.*;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;

@RestController
@RequiredArgsConstructor
public class Atelier8SearchController {
    private final IVehiculeService vehiculeService;
    private final IClientService clientService;
    private final IAgenceService agenceService;
    private final IEmployeService employeService;
    private final IReservationService reservationService;
    private final IContratService contratService;

    @GetMapping("/vehicules/ville")
    public List<VehiculeDTO> vehicule_parVille(@RequestParam String ville) {
        return vehiculeService.parVille(ville);
    }

    @GetMapping("/vehicules/statut")
    public Page<VehiculeDTO> vehicule_parStatut(@RequestParam StatutVehicule statut, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="5") int size) {
        return vehiculeService.parStatut(statut, PageRequest.of(page,size));
    }

    @GetMapping("/vehicules/disponibles")
    public List<VehiculeDTO> vehicule_disponibles(@RequestParam String ville, @RequestParam CategorieVehicule categorie, @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateDebut, @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return vehiculeService.disponibles(ville,categorie,dateDebut,dateFin);
    }

    @GetMapping("/clients/recherche")
    public List<ClientDTO> client_parNom(@RequestParam String nom) {
        return clientService.parNom(nom);
    }

    @GetMapping("/agences/ville")
    public List<AgenceDTO> agence_parVille(@RequestParam String ville) {
        return agenceService.parVille(ville);
    }

    @GetMapping("/employes/agence")
    public List<EmployeDTO> employe_parAgence(@RequestParam String nomAgence) {
        return employeService.parAgence(nomAgence);
    }

    @GetMapping("/reservations/client")
    public List<ReservationResponseDTO> reservation_parClient(@RequestParam Long clientId) {
        return reservationService.parClient(clientId);
    }

    @GetMapping("/reservations/top-clients")
    public List<TopClientDTO> reservation_topClients(@RequestParam(defaultValue="5") int limit) {
        return reservationService.topClients(PageRequest.of(0,Math.max(1,Math.min(limit,5))));
    }

    @GetMapping("/reservations/chiffre-affaires-agences")
    public List<ChiffreAffaireAgenceDTO> contrat_chiffreAffaireParAgence() {
        return contratService.chiffreAffaireParAgence();
    }
}
