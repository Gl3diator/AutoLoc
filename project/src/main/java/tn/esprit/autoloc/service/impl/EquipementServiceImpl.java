package tn.esprit.autoloc.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.mapper.EquipementMapper;

@Service
@RequiredArgsConstructor
public class EquipementServiceImpl implements IEquipementService {

    private final IEquipementRepository repository;
    private final EquipementMapper equipementMapper;

    @Override
    public Equipement create(Equipement entity) {
        if (entity.getIdEquipement() != null) {
            throw new IllegalArgumentException(
                "Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(entity);
        return repository.save(entity);
    }

    @Override
    public Equipement findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Equipement", id));
    }

    @Override
    public List<Equipement> findAll() {
        return repository.findAll();
    }

    @Override
    public Equipement update(Long id, Equipement entity) {
        Equipement existing = findById(id);
        validate(entity);
        existing.setLibelle(entity.getLibelle());
        return repository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Equipement", id);
        }
        repository.deleteById(id);
    }

    private void validate(Equipement e) {
        if (e.getLibelle() == null || e.getLibelle().isBlank()) {
            throw new IllegalArgumentException("Libellé obligatoire");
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
    public EquipementDTO creer(EquipementDTO dto) {
        Equipement entity = equipementMapper.toEntity(dto);

        Equipement saved = create(entity);
        return equipementMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EquipementDTO obtenirParId(Long id) {
        return equipementMapper.toDto(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipementDTO> listerToutes() {
        return repository.findAll().stream()
            .map(equipementMapper::toDto)
            .toList();
    }

    @Override
    @Transactional
    public EquipementDTO modifier(Long id, EquipementDTO dto) {
        Equipement entity = equipementMapper.toEntity(dto);
        Equipement saved = update(id, entity);

        return equipementMapper.toDto(saved);
    }

}
