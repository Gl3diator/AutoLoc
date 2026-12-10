package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;

import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.controller.*;
import tn.esprit.autoloc.web.dto.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class Atelier7ClientVehiculeDtoTests {

    @Autowired private IClientService clients;
    @Autowired private IVehiculeService vehicules;
    @Autowired private IAgenceService agences;

    @Test
    void clientDtoAndRest() throws Exception {
        ClientDTO dto = ClientDTO.builder()
            .nom("Client DTO")
            .prenom("Test")
            .email("client@example.com")
            .build();

        ClientDTO saved = clients.creer(dto);

        assertNotNull(saved.getId());
        assertEquals("Client DTO",
            clients.obtenirParId(saved.getId()).getNom());

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new ClientController(clients))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/clients/{id}", saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nom").value("Client DTO"))
            .andExpect(jsonPath("$.id").isNumber());

        mvc.perform(post("/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":"Client REST","prenom":"API",
                     "email":"api@example.com"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber());

        mvc.perform(get("/clients/{id}", -1))
            .andExpect(status().isNotFound());
    }

    @Test
    void vehiculeDtoAndAgencyRelation() throws Exception {
        AgenceDTO agence = agences.creer(
            AgenceDTO.builder()
                .nom("Agence DTO Test")
                .ville("Tunis")
                .build());

        VehiculeDTO dto = VehiculeDTO.builder()
            .immatriculation("DTO-VEH-001")
            .marque("Toyota")
            .modele("Yaris")
            .categorie(CategorieVehicule.CITADINE)
            .statut(StatutVehicule.DISPONIBLE)
            .tarifJournalier(new BigDecimal("100"))
            .agenceId(agence.getId())
            .build();

        VehiculeDTO saved = vehicules.creer(dto);

        assertNotNull(saved.getId());
        assertEquals(agence.getId(), saved.getAgenceId());
        assertEquals(agence.getId(),
            vehicules.obtenirParId(saved.getId()).getAgenceId());

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new VehiculeController(vehicules))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/vehicules/{id}", saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.agenceId").value(agence.getId()))
            .andExpect(jsonPath("$.immatriculation").value("DTO-VEH-001"));

        dto.setAgenceId(-1L);
        assertThrows(ResourceNotFoundException.class,
            () -> vehicules.creer(dto));

        vehicules.desaffecterVehiculeDeAgence(saved.getId());
        assertNull(vehicules.obtenirParId(saved.getId()).getAgenceId());
    }
}
