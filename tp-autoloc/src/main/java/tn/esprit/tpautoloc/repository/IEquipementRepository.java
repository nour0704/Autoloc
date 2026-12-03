package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Equipement;
import tn.esprit.tpautoloc.web.dto.EquipementUsageStatsDTO;

import java.util.List;

public interface IEquipementRepository extends JpaRepository<Equipement, Long> {

    // --- Partie I : Query Methods ---
    List<Equipement> findByLibelleContainingIgnoreCase(String libelle);

    // --- Partie II : JPQL & Statistiques DTO ---
    @Query("""
            SELECT eq FROM Equipement eq
            WHERE LOWER(eq.libelle) LIKE LOWER(CONCAT('%', :libelle, '%'))
            """)
    List<Equipement> rechercherParLibelle(@Param("libelle") String libelle);

    @Query("""
            SELECT new tn.esprit.tpautoloc.web.dto.EquipementUsageStatsDTO(
                eq.idEquipement, eq.libelle, COUNT(v)
            )
            FROM Equipement eq
            LEFT JOIN eq.vehicules v
            GROUP BY eq.idEquipement, eq.libelle
            ORDER BY COUNT(v) DESC
            """)
    List<EquipementUsageStatsDTO> statistiquesUtilisation();
}
