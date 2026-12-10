package tn.esprit.autoloc.service;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.*;
import tn.esprit.autoloc.web.dto.*;


import java.math.BigDecimal;
import java.util.List;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

public interface IReservationService {
    ReservationResponseDTO creer(ReservationRequestDTO dto);

    ReservationResponseDTO obtenirParId(Long id);
    List<ReservationResponseDTO> listerToutes();
    ReservationResponseDTO modifier(Long id, ReservationRequestDTO dto);
    ReservationResponseDTO annuler(Long id);

    Reservation create(Reservation entity);

    Reservation findById(Long id);

    List<Reservation> findAll();

    Reservation update(Long id, Reservation entity);

    Reservation annulerReservation(Long id);

    BigDecimal calculerTarif(Long id);

    void deleteById(Long id);

    long count();

    boolean existsById(Long id);

    List<ReservationResponseDTO> parClient(Long clientId);

    List<TopClientDTO> topClients(Pageable pageable);

}
