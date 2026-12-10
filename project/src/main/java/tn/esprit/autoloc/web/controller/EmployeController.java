package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import tn.esprit.autoloc.web.dto.EmployeDTO;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.service.IEmployeService;

import java.util.List;

@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
@Tag(name = "Employés")
public class EmployeController {

    private final IEmployeService service;

    @GetMapping
    @Operation(summary = "Lister Employés")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    public ResponseEntity<List<EmployeDTO>> findAll() {
        return ResponseEntity.ok(service.listerToutes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter Employe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ressource trouvée"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public ResponseEntity<EmployeDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenirParId(id));
    }

    @PostMapping
    @Operation(summary = "Créer Employe")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Ressource créée"),
        @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<EmployeDTO> create(@Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.creer(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier Employe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ressource modifiée"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public ResponseEntity<EmployeDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity.ok(service.modifier(id, dto));
    }

    @PutMapping("/{id}/agence/{agenceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterEmployeAAgence(
            @PathVariable Long id,
            @PathVariable Long agenceId) {
        service.affecterEmployeAAgence(id, agenceId);
    }

    @PutMapping("/{id}/agence")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecterEmployeDeAgence(@PathVariable Long id) {
        service.desaffecterEmployeDeAgence(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer Employe")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Ressource supprimée"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public void deleteById(@PathVariable Long id) {
        service.deleteById(id);
    }
}
