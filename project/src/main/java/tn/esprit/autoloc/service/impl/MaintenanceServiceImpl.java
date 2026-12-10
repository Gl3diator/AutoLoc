package tn.esprit.autoloc.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository repository;
    private final MaintenanceMapper maintenanceMapper;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    public Maintenance create(Maintenance entity) {
        if (entity.getIdMaintenance() != null) {
            throw new IllegalArgumentException(
                "Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(entity);
        return repository.save(entity);
    }

    @Override
    public Maintenance findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Maintenance", id));
    }

    @Override
    public List<Maintenance> findAll() {
        return repository.findAll();
    }

    @Override
    public Maintenance update(Long id, Maintenance entity) {
        Maintenance existing = findById(id);
        validate(entity);
        existing.setDateDebut(entity.getDateDebut());
        existing.setDateFin(entity.getDateFin());
        existing.setDescription(entity.getDescription());
        return repository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance", id);
        }
        repository.deleteById(id);
    }

    private void validate(Maintenance e) {
        if (e.getDateDebut() != null && e.getDateFin() != null
                && e.getDateFin().isBefore(e.getDateDebut())) {
            throw new IllegalArgumentException("Dates maintenance invalides");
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
    public MaintenanceDTO creer(MaintenanceDTO dto) {
        Maintenance entity = maintenanceMapper.toEntity(dto);

        if (dto.getVehiculeId() != null) {
            entity.setVehicule(vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Vehicule", dto.getVehiculeId())));
        }

        Maintenance saved = create(entity);
        return maintenanceMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceDTO obtenirParId(Long id) {
        return maintenanceMapper.toDto(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceDTO> listerToutes() {
        return repository.findAll().stream()
            .map(maintenanceMapper::toDto)
            .toList();
    }

    @Override
    @Transactional
    public MaintenanceDTO modifier(Long id, MaintenanceDTO dto) {
        Maintenance entity = maintenanceMapper.toEntity(dto);
        Maintenance saved = update(id, entity);

        if (dto.getVehiculeId() != null) {
            saved.setVehicule(vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Vehicule", dto.getVehiculeId())));
            saved = repository.save(saved);
        }

        return maintenanceMapper.toDto(saved);
    }

}
