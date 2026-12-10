package tn.esprit.autoloc.service.impl;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;


import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository repository;
    private final AgenceMapper agenceMapper;

    @Override
    public Agence create(Agence entity) {
        if (entity.getIdAgence() != null) {
            throw new IllegalArgumentException(
                "Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(entity);
        return repository.save(entity);
    }

    @Override
    public Agence findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Agence", id));
    }

    @Override
    public List<Agence> findAll() {
        return repository.findAll();
    }

    @Override
    public Agence update(Long id, Agence entity) {
        Agence existing = findById(id);
        validate(entity);
        existing.setNom(entity.getNom());
        existing.setVille(entity.getVille());
        existing.setAdresse(entity.getAdresse());
        existing.setTelephone(entity.getTelephone());
        return repository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        repository.deleteById(id);
    }

    private void validate(Agence e) {
        if (e.getNom() == null || e.getNom().isBlank()) {
            throw new IllegalArgumentException("Nom agence obligatoire");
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

    @Override
    @Transactional
    public AgenceDTO creer(AgenceDTO dto) {
        Agence agence = agenceMapper.toEntity(dto);
        Agence saved = create(agence);
        return agenceMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDTO obtenirParId(Long id) {
        return agenceMapper.toDto(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> listerToutes() {
        return repository.findAll().stream()
            .map(agenceMapper::toDto)
            .toList();
    }

    @Override
    @Transactional
    public AgenceDTO modifier(Long id, AgenceDTO dto) {
        Agence agence = agenceMapper.toEntity(dto);
        return agenceMapper.toDto(update(id, agence));
    }


    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> parVille(String ville) {
        
        return repository.findByVille(ville).stream().map(agenceMapper::toDto).toList();
    }

}
