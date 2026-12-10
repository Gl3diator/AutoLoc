package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.controller.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class Atelier7ContratPaiementDtoTests {

    @Autowired private IContratService contrats;
    @Autowired private IPaiementService paiements;

    @Test
    void contratDtoAndRest() throws Exception {
        ContratDTO dto = ContratDTO.builder()
            .dateSignature(LocalDate.now())
            .montantTotal(new BigDecimal("480"))
            .valide(true)
            .build();

        ContratDTO saved = contrats.creer(dto);
        assertNotNull(saved.getId());
        assertEquals(0, saved.getMontantTotal()
            .compareTo(new BigDecimal("480")));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new ContratController(contrats))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/contrats/{id}", saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.montantTotal").value(480));

        mvc.perform(post("/contrats")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"montantTotal":350,"valide":true}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber());

        mvc.perform(get("/contrats/{id}", -1))
            .andExpect(status().isNotFound());
    }

    @Test
    void paiementReadOnlyDto() throws Exception {
        Contrat contrat = new Contrat();
        contrat.setMontantTotal(new BigDecimal("500"));

        Paiement paiement = new Paiement();
        paiement.setMontant(new BigDecimal("150"));
        paiement.setDatePaiement(LocalDate.now());
        paiement.setContrat(contrat);
        contrat.getPaiements().add(paiement);

        Contrat saved = contrats.create(contrat);
        assertNotNull(saved.getIdContrat());

        Long paiementId = paiement.getIdPaiement();
        assertNotNull(paiementId);

        PaiementDTO dto = paiements.obtenirParId(paiementId);
        assertEquals(saved.getIdContrat(), dto.getContratId());
        assertEquals(0, dto.getMontant()
            .compareTo(new BigDecimal("150")));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new PaiementController(paiements))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/paiements/{id}", paiementId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.contratId")
                .value(saved.getIdContrat()));

        mvc.perform(get("/paiements/{id}", -1))
            .andExpect(status().isNotFound());
    }
}
