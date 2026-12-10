package tn.esprit.tpautoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.repository.IReservationRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class VehiculeReleaseScheduler {

    private final IVehiculeRepository vehiculeRepository;
    private final IReservationRepository reservationRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void libererVehicules() {
        LocalDate aujourdhui = LocalDate.now();
        List<Vehicule> vehicules = vehiculeRepository.trouverVehiculesAReleaser(aujourdhui);

        int liberes = 0;
        for (Vehicule vehicule : vehicules) {
            List<Reservation> reservations = reservationRepository.findByVehicule_IdVehiculeAndStatutNot(
                    vehicule.getId(), StatutReservation.ANNULEE);

            boolean aReservationActive = false;
            for (Reservation r : reservations) {
                if (r.getStatut() == StatutReservation.CONFIRMEE && r.getDateFin() != null) {
                    if (r.getDateFin().isBefore(aujourdhui)) {
                        r.setStatut(StatutReservation.TERMINEE);
                        reservationRepository.save(r);
                    } else {
                        aReservationActive = true;
                    }
                }
            }

            if (!aReservationActive) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);
                liberes++;
                log.info("[SCHEDULER] Vehicule {} libere", vehicule.getImmatriculation());
            } else {
                log.info("[SCHEDULER] Vehicule {} conserve (autre reservation active)", vehicule.getImmatriculation());
            }
        }

        log.info("[SCHEDULER] {} vehicule(s) libere(s)", liberes);
    }
}
