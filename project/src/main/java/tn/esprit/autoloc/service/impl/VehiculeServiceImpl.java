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
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository repository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public Vehicule create(Vehicule entity) {
        if (entity.getIdVehicule() != null) {
            throw new IllegalArgumentException(
                "Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(entity);
        return repository.save(entity);
    }

    @Override
    public Vehicule findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Vehicule", id));
    }

    @Override
    public List<Vehicule> findAll() {
        return repository.findAll();
    }

    @Override
    public Vehicule update(Long id, Vehicule entity) {
        Vehicule existing = findById(id);
        validate(entity);
        existing.setImmatriculation(entity.getImmatriculation());
        existing.setMarque(entity.getMarque());
        existing.setModele(entity.getModele());
        existing.setCategorie(entity.getCategorie());
        existing.setTarifJournalier(entity.getTarifJournalier());
        existing.setStatut(entity.getStatut());
        return repository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        repository.deleteById(id);
    }

    private void validate(Vehicule e) {
        if (e.getTarifJournalier() != null
                && e.getTarifJournalier().signum() < 0) {
            throw new IllegalArgumentException("Tarif négatif interdit");
        }
    }

    @Override
    @Transactional
    public void affecterVehiculeAAgence(Long vehiculeId, Long agenceId) {
        Vehicule entity = findById(vehiculeId);

        Agence agence = agenceRepository.findById(agenceId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Agence", agenceId));

        entity.setAgence(agence);
        repository.save(entity);
    }

    @Override
    @Transactional
    public void desaffecterVehiculeDeAgence(Long vehiculeId) {
        Vehicule entity = findById(vehiculeId);

        if (entity.getAgence() == null) {
            return;
        }

        entity.setAgence(null);
        repository.save(entity);
    }

    @Override
    public long count() {
        return repository.count();
    }

    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    private Agence resoudreAgence(Long agenceId) {
        return agenceRepository.findById(agenceId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Agence", agenceId));
    }

    @Override
    @Transactional
    public VehiculeDTO creer(VehiculeDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);

        // The mapper ignores JPA relationships.
        // Resolve the provided agency ID through the repository.
        if (dto.getAgenceId() != null) {
            vehicule.setAgence(resoudreAgence(dto.getAgenceId()));
        }

        Vehicule saved = create(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO obtenirParId(Long id) {
        return vehiculeMapper.toDto(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> listerToutes() {
        return repository.findAll().stream()
            .map(vehiculeMapper::toDto)
            .toList();
    }

    @Override
    @Transactional
    public VehiculeDTO modifier(Long id, VehiculeDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        Vehicule updated = update(id, vehicule);

        if (dto.getAgenceId() != null) {
            updated.setAgence(resoudreAgence(dto.getAgenceId()));
            updated = repository.save(updated);
        }

        // Null agenceId on PUT preserves the existing association.
        // Explicit unassignment remains the Part 1 PUT endpoint.
        return vehiculeMapper.toDto(updated);
    }


    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> parVille(String ville) {
        
        return repository.findByAgenceVille(ville).stream().map(vehiculeMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculeDTO> parStatut(StatutVehicule statut, Pageable pageable) {
        
        return repository.findByStatut(statut,pageable).map(vehiculeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> disponibles(String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin) {
        
        if (dateFin.isBefore(dateDebut))
            throw new IllegalArgumentException("Periode invalide");

        return repository.rechercherVehiculesDisponibles(ville,categorie,dateDebut,dateFin).stream().map(vehiculeMapper::toDto).toList();
    }

}
