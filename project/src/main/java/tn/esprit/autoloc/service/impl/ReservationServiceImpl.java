package tn.esprit.autoloc.service.impl;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;


import java.math.BigDecimal;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.enums.StatutReservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.observer.ReservationSubject;
import tn.esprit.autoloc.service.factory.TarificationStrategyFactory;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository repository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationMapper reservationMapper;
    private final ReservationSubject reservationSubject;
    private final TarificationStrategyFactory tarificationStrategyFactory;

    @Override
    @Transactional
    public Reservation create(Reservation entity) {
        if (entity.getIdReservation() != null) {
            throw new IllegalArgumentException(
                "Un nouvel objet ne doit pas avoir d'identifiant");
        }

        validate(entity);

        Reservation saved = repository.save(entity);

        if (saved.getStatut() == StatutReservation.CONFIRMEE) {
            reservationSubject.notifierConfirmation(saved);
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public BigDecimal calculerTarif(Long id) {
        Reservation reservation = findById(id);

        if (reservation.getVehicule() == null) {
            throw new IllegalArgumentException(
                "Aucun véhicule associé à la réservation");
        }

        return tarificationStrategyFactory
                .resoudre(reservation)
                .calculerTarif(
                    reservation.getVehicule(),
                    reservation
                );
    }

    @Override
    public Reservation findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Reservation", id));
    }

    @Override
    public List<Reservation> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public Reservation update(Long id, Reservation entity) {
        Reservation existing = findById(id);
        validate(entity);

        StatutReservation ancienStatut = existing.getStatut();

        existing.setDateDebut(entity.getDateDebut());
        existing.setDateFin(entity.getDateFin());
        existing.setStatut(entity.getStatut());

        Reservation saved = repository.save(existing);

        if (saved.getStatut() != ancienStatut) {
            if (saved.getStatut() == StatutReservation.CONFIRMEE) {
                reservationSubject.notifierConfirmation(saved);
            } else if (saved.getStatut() == StatutReservation.ANNULEE) {
                reservationSubject.notifierAnnulation(saved);
            }
        }

        return saved;
    }

    @Transactional
    public Reservation annulerReservation(Long id) {
        Reservation reservation = findById(id);

        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return reservation;
        }

        reservation.setStatut(StatutReservation.ANNULEE);

        Reservation saved = repository.save(reservation);

        log.info("Reservation #{} annulee",
                saved.getIdReservation());

        reservationSubject.notifierAnnulation(saved);

        return saved;
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        repository.deleteById(id);
    }

    private void validate(Reservation e) {
        if (e.getDateDebut() != null && e.getDateFin() != null
                && e.getDateFin().isBefore(e.getDateDebut())) {
            throw new IllegalArgumentException(
                "Dates réservation invalides");
        }
    }

    @Override
    public long count() {
        return repository.count();
    }

    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    private ReservationResponseDTO versDto(Reservation reservation) {
        ReservationResponseDTO dto =
            reservationMapper.toDto(reservation);

        // MapStruct ignores tarifEstime, as specified in Part 2.
        // The service calculates it using the existing Strategy factory.
        if (reservation.getVehicule() != null
                && reservation.getDateDebut() != null
                && reservation.getDateFin() != null
                && reservation.getDateFin()
                    .isAfter(reservation.getDateDebut())) {

            BigDecimal tarif = tarificationStrategyFactory
                .resoudre(reservation)
                .calculerTarif(
                    reservation.getVehicule(),
                    reservation
                );

            dto.setTarifEstime(tarif);
        }

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO obtenirParId(Long id) {
        Reservation reservation = findById(id);
        return versDto(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> listerToutes() {
        return repository.findAll().stream()
            .map(this::versDto)
            .toList();
    }

    @Override
    @Transactional
    public ReservationResponseDTO modifier(
            Long id, ReservationRequestDTO dto) {

        Reservation reservation = findById(id);

        // Resolve association IDs before changing the entity.
        var client = dto.getClientId() == null
            ? reservation.getClient()
            : clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Client", dto.getClientId()));

        var vehicule = dto.getVehiculeId() == null
            ? reservation.getVehicule()
            : vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Vehicule", dto.getVehiculeId()));

        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setClient(client);
        reservation.setVehicule(vehicule);

        validate(reservation);

        Reservation saved = repository.save(reservation);
        return versDto(saved);
    }

    @Override
    @Transactional
    public ReservationResponseDTO annuler(Long id) {
        Reservation saved = annulerReservation(id);
        return versDto(saved);
    }


    @Override
    @Transactional
    public ReservationResponseDTO creer(ReservationRequestDTO dto) {
        var client = clientRepository.findById(dto.getClientId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Client", dto.getClientId()));

        var vehicule = vehiculeRepository.findById(dto.getVehiculeId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Vehicule", dto.getVehiculeId()));

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        Reservation saved = create(reservation);
        return versDto(saved);
    }


    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> parClient(Long clientId) {
        
        return repository.findByClientIdClient(clientId).stream().map(r -> obtenirParId(r.getIdReservation())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopClientDTO> topClients(Pageable pageable) {
        
        return repository.topClients(pageable);
    }

}
