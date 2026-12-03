package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Maintenance;
import tn.esprit.tpautoloc.web.dto.MaintenanceVehiculeStatsDTO;

import java.time.LocalDate;
import java.util.List;

public interface IMaintenanceRepository extends JpaRepository<Maintenance, Long> {

    // --- Partie I : Query Methods ---
    List<Maintenance> findByVehicule_IdVehicule(Long vehiculeId);

    List<Maintenance> findByDateDebutBetween(LocalDate debut, LocalDate fin);

    // --- Partie II : JPQL & Statistiques DTO ---
    @Query("""
            SELECT m FROM Maintenance m
            WHERE m.dateDebut <= :aujourdhui
              AND (m.dateFin IS NULL OR m.dateFin >= :aujourdhui)
            """)
    List<Maintenance> trouverMaintenancesEnCours(@Param("aujourdhui") LocalDate aujourdhui);

    @Query("""
            SELECT new tn.esprit.tpautoloc.web.dto.MaintenanceVehiculeStatsDTO(
                v.idVehicule, v.immatriculation, COUNT(m)
            )
            FROM Maintenance m
            JOIN m.vehicule v
            GROUP BY v.idVehicule, v.immatriculation
            ORDER BY COUNT(m) DESC
            """)
    List<MaintenanceVehiculeStatsDTO> statistiquesParVehicule();
}
