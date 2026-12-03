package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Agence;
import tn.esprit.tpautoloc.web.dto.AgenceStatsDTO;

import java.util.List;
import java.util.Optional;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // --- Partie I : Exercice 5 (Query Methods) ---
    Optional<Agence> findByVille(String ville);

    Optional<Agence> findByNomContaining(String nom);

    // --- Partie II : JPQL & Statistiques DTO ---
    @Query("""
            SELECT a FROM Agence a
            WHERE LOWER(a.nom) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(a.ville) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Agence> rechercherParMotCle(@Param("keyword") String keyword);

    @Query("""
            SELECT new tn.esprit.tpautoloc.web.dto.AgenceStatsDTO(
                a.idAgence, a.nom, a.ville, COUNT(DISTINCT v), COUNT(DISTINCT e)
            )
            FROM Agence a
            LEFT JOIN a.vehicules v
            LEFT JOIN a.employes e
            GROUP BY a.idAgence, a.nom, a.ville
            ORDER BY a.nom ASC
            """)
    List<AgenceStatsDTO> statistiquesAgences();
}
