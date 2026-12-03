package tn.esprit.tpautoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.Client;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IClientRepository;
import tn.esprit.tpautoloc.repository.IReservationRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.service.IReservationService;
import tn.esprit.tpautoloc.service.observer.ReservationSubject;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;
import tn.esprit.tpautoloc.web.dto.ReservationResponseDTO;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;
import tn.esprit.tpautoloc.web.mapper.ReservationMapper;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationMapper reservationMapper;

    @Autowired(required = false)
    private ReservationSubject reservationSubject;

    @Override
    public ReservationResponseDTO creer(ReservationRequestDTO dto) {
        if (dto.getDateDebut() != null && dto.getDateFin() != null &&
                dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        Client client = null;
        if (dto.getClientId() != null) {
            client = clientRepository.findById(dto.getClientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client introuvable", dto.getClientId()));
        }
        Vehicule vehicule = null;
        if (dto.getVehiculeId() != null) {
            vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", dto.getVehiculeId()));
        }
        Reservation reservation = Reservation.builder()
                .client(client)
                .vehicule(vehicule)
                .dateDebut(dto.getDateDebut())
                .dateFin(dto.getDateFin())
                .statut(StatutReservation.CONFIRMEE)
                .build();
        Reservation saved = reservationRepository.save(reservation);
        if (reservationSubject != null) {
            reservationSubject.notifierConfirmation(saved);
        }
        return reservationMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO obtenirParId(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable", id));
        return reservationMapper.toDto(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> listerToutes() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    public ReservationResponseDTO update(Long id, ReservationRequestDTO dto) {
        Reservation existant = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable", id));
        if (dto.getDateDebut() != null && dto.getDateFin() != null &&
                dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        if (dto.getClientId() != null) {
            Client client = clientRepository.findById(dto.getClientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client introuvable", dto.getClientId()));
            existant.setClient(client);
        }
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", dto.getVehiculeId()));
            existant.setVehicule(vehicule);
        }
        existant.setDateDebut(dto.getDateDebut());
        existant.setDateFin(dto.getDateFin());
        Reservation saved = reservationRepository.save(existant);
        return reservationMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation introuvable", id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return reservationRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return reservationRepository.existsById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopClientDTO> topClients(Pageable pageable) {
        return reservationRepository.topClients(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByClientId(Long clientId) {
        return reservationRepository.findByClientIdClient(clientId).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByStatut(StatutReservation statut) {
        return reservationRepository.findByStatut(statut).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByDateDebutBetween(LocalDate debut, LocalDate fin) {
        return reservationRepository.findByDateDebutBetween(debut, fin).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByDateFinAfter(LocalDate date) {
        return reservationRepository.findByDateFinAfter(date).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByStatutAndAgenceId(StatutReservation statut, Long agenceId) {
        return reservationRepository.findByStatutAndVehiculeAgenceIdAgence(statut, agenceId).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByVehiculeIdAndStatut(Long vehiculeId, StatutReservation statut) {
        return reservationRepository.existsByVehicule_IdVehiculeAndStatut(vehiculeId, statut);
    }
}
