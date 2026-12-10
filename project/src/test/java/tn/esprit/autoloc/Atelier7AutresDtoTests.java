package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.controller.*;
import tn.esprit.autoloc.web.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class Atelier7AutresDtoTests {

    @Autowired private IAgenceRepository agences;
    @Autowired private IVehiculeRepository vehiculeRepo;
    @Autowired private IEmployeService employes;
    @Autowired private IEquipementService equipements;
    @Autowired private IMaintenanceService maintenances;

    @Test
    void employeDto() throws Exception {
        Agence agence = new Agence();
        agence.setNom("Agence Employe DTO");
        agence = agences.saveAndFlush(agence);

        EmployeDTO saved = employes.creer(EmployeDTO.builder()
            .nom("Test")
            .prenom("Employe")
            .role(RoleEmploye.AGENT)
            .agenceId(agence.getIdAgence())
            .build());

        assertNotNull(saved.getId());
        assertEquals(agence.getIdAgence(), saved.getAgenceId());

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new EmployeController(employes))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/employes/{id}", saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.agenceId").value(agence.getIdAgence()))
            .andExpect(jsonPath("$.nom").value("Test"));
    }

    @Test
    void equipementDto() throws Exception {
        EquipementDTO saved = equipements.creer(
            EquipementDTO.builder().libelle("GPS DTO").build());

        assertNotNull(saved.getId());

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new EquipementController(equipements))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/equipements/{id}", saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.libelle").value("GPS DTO"));

        mvc.perform(get("/equipements/{id}", -1))
            .andExpect(status().isNotFound());
    }

    @Test
    void maintenanceDto() throws Exception {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("MAINT-DTO-001");
        vehicule.setTarifJournalier(new BigDecimal("100"));
        vehicule = vehiculeRepo.saveAndFlush(vehicule);

        MaintenanceDTO saved = maintenances.creer(
            MaintenanceDTO.builder()
                .dateDebut(LocalDate.now())
                .dateFin(LocalDate.now().plusDays(1))
                .description("Révision DTO")
                .vehiculeId(vehicule.getIdVehicule())
                .build());

        assertNotNull(saved.getId());
        assertEquals(vehicule.getIdVehicule(), saved.getVehiculeId());

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new MaintenanceController(maintenances))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/maintenances/{id}", saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.vehiculeId")
                .value(vehicule.getIdVehicule()))
            .andExpect(jsonPath("$.description").value("Révision DTO"));
    }
}
