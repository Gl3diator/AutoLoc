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
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.controller.*;
import tn.esprit.autoloc.web.validator.ReservationRequestValidator;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class Atelier7ReservationDtoTests {

    @Autowired private IReservationService reservations;
    @Autowired private IReservationRepository reservationRepo;
    @Autowired private IClientRepository clients;
    @Autowired private IVehiculeRepository vehicules;

    private Reservation preparerReservation() {
        Client client = new Client();
        client.setNom("Test");
        client.setPrenom("Aya");
        client.setEmail("aya@example.com");
        client.setTelephone("12345678");
        client = clients.saveAndFlush(client);

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("RES-DTO-001");
        vehicule.setMarque("Toyota");
        vehicule.setModele("Yaris");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setTarifJournalier(new BigDecimal("100"));
        vehicule = vehicules.saveAndFlush(vehicule);

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(LocalDate.now().plusDays(2));
        reservation.setDateFin(LocalDate.now().plusDays(5));
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        return reservationRepo.saveAndFlush(reservation);
    }

    @Test
    void reservationResponseDtoAndRest() throws Exception {
        Reservation saved = preparerReservation();
        Long id = saved.getIdReservation();

        ReservationResponseDTO dto =
            reservations.obtenirParId(id);

        assertEquals(id, dto.getId());
        assertEquals("Aya Test", dto.getClientNomComplet());
        assertEquals("RES-DTO-001",
            dto.getVehiculeImmatriculation());
        assertNotNull(dto.getTarifEstime());
        assertTrue(dto.getTarifEstime().signum() > 0);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new ReservationController(reservations, new ReservationRequestValidator()))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/reservations/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.clientNomComplet")
                .value("Aya Test"))
            .andExpect(jsonPath("$.vehiculeImmatriculation")
                .value("RES-DTO-001"))
            .andExpect(jsonPath("$.tarifEstime").isNumber());

        mvc.perform(get("/reservations/{id}", -1))
            .andExpect(status().isNotFound());
    }

    @Test
    void reservationUpdateAndCancellation() throws Exception {
        Reservation saved = preparerReservation();
        Long id = saved.getIdReservation();

        LocalDate debut = LocalDate.now().plusDays(4);
        LocalDate fin = debut.plusDays(3);

        ReservationRequestDTO request =
            ReservationRequestDTO.builder()
                .clientId(saved.getClient().getIdClient())
                .vehiculeId(saved.getVehicule().getIdVehicule())
                .dateDebut(debut)
                .dateFin(fin)
                .build();

        ReservationResponseDTO updated =
            reservations.modifier(id, request);

        assertEquals(debut, updated.getDateDebut());
        assertEquals(fin, updated.getDateFin());
        assertEquals(
            saved.getClient().getIdClient(),
            updated.getClientId());

        ReservationResponseDTO cancelled =
            reservations.annuler(id);

        assertEquals(StatutReservation.ANNULEE,
            cancelled.getStatut());

        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new ReservationController(reservations, new ReservationRequestValidator()))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(patch("/reservations/{id}/annuler", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.statut")
                .value("ANNULEE"));

        mvc.perform(get("/reservations/{id}/tarif", id))
            .andExpect(status().isOk());

        request.setClientId(-1L);
        assertThrows(
            tn.esprit.autoloc.exception.ResourceNotFoundException.class,
            () -> reservations.modifier(id, request));
    }
}
