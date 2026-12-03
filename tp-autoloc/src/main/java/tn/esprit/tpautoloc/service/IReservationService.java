package tn.esprit.tpautoloc.service;

import org.springframework.data.domain.Pageable;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;
import tn.esprit.tpautoloc.web.dto.ReservationResponseDTO;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    ReservationResponseDTO creer(ReservationRequestDTO dto);
    default ReservationResponseDTO create(ReservationRequestDTO dto) {
        return creer(dto);
    }

    ReservationResponseDTO obtenirParId(Long id);
    default ReservationResponseDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<ReservationResponseDTO> listerToutes();
    default List<ReservationResponseDTO> findAll() {
        return listerToutes();
    }

    ReservationResponseDTO update(Long id, ReservationRequestDTO dto);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    List<TopClientDTO> topClients(Pageable pageable);

    List<ReservationResponseDTO> findByClientId(Long clientId);
    List<ReservationResponseDTO> findByStatut(StatutReservation statut);
    List<ReservationResponseDTO> findByDateDebutBetween(LocalDate debut, LocalDate fin);
    List<ReservationResponseDTO> findByDateFinAfter(LocalDate date);
    List<ReservationResponseDTO> findByStatutAndAgenceId(StatutReservation statut, Long agenceId);
    boolean existsByVehiculeIdAndStatut(Long vehiculeId, StatutReservation statut);
}
