package tn.esprit.autoloc;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;

import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.validator.ReservationRequestValidator;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class Atelier7ValidationTests {

    @Test
    void clientEmailInvalide() {
        ClientDTO dto = ClientDTO.builder()
            .nom("Ben Salah")
            .prenom("Aya")
            .email("invalid-email")
            .build();

        try (ValidatorFactory factory =
                 Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(dto).stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                    .equals("email")));
        }
    }

    @Test
    void vehiculeSansImmatriculation() {
        VehiculeDTO dto = VehiculeDTO.builder()
            .tarifJournalier(new BigDecimal("100"))
            .build();

        try (ValidatorFactory factory =
                 Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(dto).stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                    .equals("immatriculation")));
        }
    }

    @Test
    void paiementMontantNulOuNegatif() {
        try (ValidatorFactory factory =
                 Validation.buildDefaultValidatorFactory()) {

            for (String montant : new String[]{"0", "-10"}) {
                PaiementDTO dto = PaiementDTO.builder()
                    .montant(new BigDecimal(montant))
                    .build();

                assertTrue(factory.getValidator().validate(dto).stream()
                    .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("montant")));
            }
        }
    }

    @Test
    void reservationSansDates() {
        ReservationRequestDTO dto =
            ReservationRequestDTO.builder().build();

        try (ValidatorFactory factory =
                 Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(dto);

            assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("dateDebut")));
            assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("dateFin")));
        }
    }

    @Test
    void reservationDatesInversees() {
        ReservationRequestDTO dto = ReservationRequestDTO.builder()
            .dateDebut(LocalDate.now().plusDays(5))
            .dateFin(LocalDate.now().plusDays(2))
            .build();

        BeanPropertyBindingResult errors =
            new BeanPropertyBindingResult(dto, "reservation");

        new ReservationRequestValidator().validate(dto, errors);

        assertTrue(errors.hasFieldErrors("dateFin"));
    }

    @Test
    void reservationDatesValides() {
        ReservationRequestDTO dto = ReservationRequestDTO.builder()
            .clientId(1L)
            .vehiculeId(1L)
            .dateDebut(LocalDate.now().plusDays(1))
            .dateFin(LocalDate.now().plusDays(3))
            .build();

        BeanPropertyBindingResult errors =
            new BeanPropertyBindingResult(dto, "reservation");

        new ReservationRequestValidator().validate(dto, errors);

        assertFalse(errors.hasErrors());

        try (ValidatorFactory factory =
                 Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(dto).isEmpty());
        }
    }
}
