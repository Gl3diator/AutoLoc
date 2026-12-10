package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import tn.esprit.autoloc.web.dto.VehiculeDTO;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules")
public class VehiculeController {

    private final IVehiculeService service;

    @GetMapping
    @Operation(summary = "Lister Véhicules")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    public ResponseEntity<List<VehiculeDTO>> findAll() {
        return ResponseEntity.ok(service.listerToutes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter Vehicule")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ressource trouvée"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public ResponseEntity<VehiculeDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenirParId(id));
    }

    @PostMapping
    @Operation(summary = "Créer Vehicule")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Ressource créée"),
        @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<VehiculeDTO> create(@Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.creer(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier Vehicule")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ressource modifiée"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public ResponseEntity<VehiculeDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.ok(service.modifier(id, dto));
    }

    @PutMapping("/{id}/agence/{agenceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterVehiculeAAgence(
            @PathVariable Long id,
            @PathVariable Long agenceId) {
        service.affecterVehiculeAAgence(id, agenceId);
    }

    @PutMapping("/{id}/agence")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecterVehiculeDeAgence(@PathVariable Long id) {
        service.desaffecterVehiculeDeAgence(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer Vehicule")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Ressource supprimée"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public void deleteById(@PathVariable Long id) {
        service.deleteById(id);
    }
}
