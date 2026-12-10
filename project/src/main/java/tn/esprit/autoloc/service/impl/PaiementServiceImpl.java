package tn.esprit.autoloc.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

@Service
@RequiredArgsConstructor
public class PaiementServiceImpl implements IPaiementService {

    private final IPaiementRepository repository;
    private final PaiementMapper paiementMapper;

    @Override
    public Paiement findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Paiement", id));
    }

    @Override
    public List<Paiement> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PaiementDTO obtenirParId(Long id) {
        return paiementMapper.toDto(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDTO> listerToutes() {
        return repository.findAll().stream()
            .map(paiementMapper::toDto)
            .toList();
    }

}
