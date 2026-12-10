package tn.esprit.autoloc.web.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiculeDTO {

    private Long id;
    @NotBlank(message = "L’immatriculation est obligatoire")
    private String immatriculation;
    @NotBlank(message = "La marque est obligatoire")
    private String marque;
    @NotBlank(message = "Le modèle est obligatoire")
    private String modele;
    @NotNull(message = "La catégorie est obligatoire")
    private CategorieVehicule categorie;
    @NotNull(message = "Le tarif est obligatoire")
    @Positive(message = "Le tarif doit être strictement positif")
    private BigDecimal tarifJournalier;
    private StatutVehicule statut;
    @NotNull(message = "L’agence est obligatoire")
    private Long agenceId;
}
