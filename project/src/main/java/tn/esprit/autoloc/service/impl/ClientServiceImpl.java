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
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.web.mapper.ClientMapper;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {

    private final IClientRepository repository;
    private final ClientMapper clientMapper;

    @Override
    public Client create(Client entity) {
        if (entity.getIdClient() != null) {
            throw new IllegalArgumentException(
                "Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(entity);
        return repository.save(entity);
    }

    @Override
    public Client findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Client", id));
    }

    @Override
    public List<Client> findAll() {
        return repository.findAll();
    }

    @Override
    public Client update(Long id, Client entity) {
        Client existing = findById(id);
        validate(entity);
        existing.setNom(entity.getNom());
        existing.setPrenom(entity.getPrenom());
        existing.setEmail(entity.getEmail());
        existing.setTelephone(entity.getTelephone());
        existing.setNumPermis(entity.getNumPermis());
        existing.setDateInscription(entity.getDateInscription());
        return repository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Client", id);
        }
        repository.deleteById(id);
    }

    private void validate(Client e) {
        if (e.getNom() == null || e.getNom().isBlank()
                || e.getEmail() == null || e.getEmail().isBlank()) {
            throw new IllegalArgumentException("Nom et email obligatoires");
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
    public ClientDTO creer(ClientDTO dto) {
        Client client = clientMapper.toEntity(dto);
        Client saved = create(client);
        return clientMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDTO obtenirParId(Long id) {
        return clientMapper.toDto(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDTO> listerToutes() {
        return repository.findAll().stream()
            .map(clientMapper::toDto)
            .toList();
    }

    @Override
    @Transactional
    public ClientDTO modifier(Long id, ClientDTO dto) {
        Client client = clientMapper.toEntity(dto);
        return clientMapper.toDto(update(id, client));
    }


    @Override
    @Transactional(readOnly = true)
    public List<ClientDTO> parNom(String nom) {
        
        return repository.findByNomContaining(nom).stream().map(clientMapper::toDto).toList();
    }

}
