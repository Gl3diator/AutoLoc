package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.controller.AgenceController;
import tn.esprit.autoloc.web.controller.GlobalExceptionHandler;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class Atelier7AgenceDtoTests {

    @Autowired
    private IAgenceService agences;

    @Test
    void dtoServiceAndRest() throws Exception {
        AgenceDTO dto = AgenceDTO.builder()
            .nom("AutoLoc DTO Test")
            .ville("Tunis")
            .build();

        AgenceDTO saved = agences.creer(dto);
        assertNotNull(saved.getId());
        assertEquals("Tunis", agences.obtenirParId(saved.getId()).getVille());

        assertTrue(agences.listerToutes().stream()
            .anyMatch(a -> a.getId().equals(saved.getId())));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new AgenceController(agences))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/agences/{id}", saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.nom").value("AutoLoc DTO Test"));

        mvc.perform(post("/agences")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"Agence REST DTO\",\"ville\":\"Sfax\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber());

        mvc.perform(get("/agences/{id}", -1))
            .andExpect(status().isNotFound());

        AgenceDTO updated = AgenceDTO.builder()
            .nom("AutoLoc DTO Updated")
            .ville("Sfax")
            .build();

        assertEquals("Sfax",
            agences.modifier(saved.getId(), updated).getVille());
    }
}
