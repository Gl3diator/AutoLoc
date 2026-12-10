package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import tn.esprit.autoloc.web.dto.EquipementDTO;
import org.springframework.http.ResponseEntity;
import tn.esprit.autoloc.service.IEquipementService;

import java.util.List;

@RestController
@RequestMapping("/equipements")
@RequiredArgsConstructor
@Tag(name = "Équipements")
public class EquipementController {

    private final IEquipementService service;

    @GetMapping
    @Operation(summary = "Lister Équipements")
    @ApiResponse(responseCode = "200", description = "Liste retournée")
    public ResponseEntity<List<EquipementDTO>> findAll() {
        return ResponseEntity.ok(service.listerToutes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter Equipement")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ressource trouvée"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public ResponseEntity<EquipementDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenirParId(id));
    }

    @PostMapping
    @Operation(summary = "Créer Equipement")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Ressource créée"),
        @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<EquipementDTO> create(@Valid @RequestBody EquipementDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.creer(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier Equipement")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ressource modifiée"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public ResponseEntity<EquipementDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody EquipementDTO dto) {
        return ResponseEntity.ok(service.modifier(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer Equipement")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Ressource supprimée"),
        @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    public void deleteById(@PathVariable Long id) {
        service.deleteById(id);
    }
}
