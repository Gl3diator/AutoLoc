package tn.esprit.autoloc.service.impl;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.util.List;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public Contrat create(Contrat contrat) {
        if (contrat.getIdContrat() != null) {
            throw new IllegalArgumentException(
                "Un nouveau contrat ne doit pas avoir d'identifiant"
            );
        }

        validate(contrat);

        if (contrat.getPaiements() != null) {
            for (Paiement paiement : contrat.getPaiements()) {
                paiement.setContrat(contrat);
            }
        }

        return contratRepository.save(contrat);
    }

    @Override
    public Contrat findById(Long id) {
        return contratRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Contrat", id)
            );
    }

    @Override
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    @Override
    public Contrat update(Long id, Contrat contrat) {
        Contrat existing = findById(id);

        validate(contrat);

        existing.setDateSignature(contrat.getDateSignature());
        existing.setMontantTotal(contrat.getMontantTotal());
        existing.setValide(contrat.isValide());

        return contratRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }

        contratRepository.deleteById(id);
    }

    private void validate(Contrat contrat) {
        BigDecimal montant = contrat.getMontantTotal();

        if (montant != null && montant.signum() < 0) {
            throw new IllegalArgumentException(
                "Le montant total ne peut pas être négatif"
            );
        }
    }

    @Override
    public long count() {
        return contratRepository.count();
    }

    @Override
    public boolean existsById(Long id) {
        return contratRepository.existsById(id);
    }

    @Override
    @Transactional
    public ContratDTO creer(ContratDTO dto) {
        Contrat contrat = contratMapper.toEntity(dto);

        if (dto.getReservationId() != null) {
            contrat.setReservation(reservationRepository
                .findById(dto.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Reservation", dto.getReservationId())));
        }

        Contrat saved = create(contrat);
        return contratMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO obtenirParId(Long id) {
        return contratMapper.toDto(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> listerToutes() {
        return contratRepository.findAll().stream()
            .map(contratMapper::toDto)
            .toList();
    }

    @Override
    @Transactional
    public ContratDTO modifier(Long id, ContratDTO dto) {
        Contrat contrat = contratMapper.toEntity(dto);
        Contrat saved = update(id, contrat);

        if (dto.getReservationId() != null) {
            saved.setReservation(reservationRepository
                .findById(dto.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Reservation", dto.getReservationId())));
            saved = contratRepository.save(saved);
        }

        return contratMapper.toDto(saved);
    }


    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence() {
        
        return contratRepository.chiffreAffaireParAgence();
    }

}
