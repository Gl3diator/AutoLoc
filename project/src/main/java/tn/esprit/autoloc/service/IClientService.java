package tn.esprit.autoloc.service;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;


import java.util.List;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDTO;

public interface IClientService {
    ClientDTO creer(ClientDTO dto);
    ClientDTO obtenirParId(Long id);
    List<ClientDTO> listerToutes();
    ClientDTO modifier(Long id, ClientDTO dto);

    Client create(Client entity);
    Client findById(Long id);
    List<Client> findAll();
    Client update(Long id, Client entity);
    void deleteById(Long id);

    long count();
    boolean existsById(Long id);

    List<ClientDTO> parNom(String nom);

}
