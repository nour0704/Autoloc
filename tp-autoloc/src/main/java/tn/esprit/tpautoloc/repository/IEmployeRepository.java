package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Employe;
import tn.esprit.tpautoloc.domain.enums.RoleEmploye;
import tn.esprit.tpautoloc.web.dto.EmployeRoleStatsDTO;

import java.util.List;

public interface IEmployeRepository extends JpaRepository<Employe, Long> {

    // --- Partie I : Exercice 4 (Query Methods) ---
    List<Employe> findByAgenceNom(String nomAgence);

    List<Employe> findByAgence_IdAgenceAndRole(Long agenceId, RoleEmploye role);

    List<Employe> findByNomContaining(String nom);

    // --- Partie II : JPQL & Statistiques DTO ---
    @Query("""
            SELECT e FROM Employe e
            WHERE e.agence.idAgence = :agenceId
              AND e.role = :role
            """)
    List<Employe> rechercherParAgenceEtRole(
            @Param("agenceId") Long agenceId,
            @Param("role") RoleEmploye role);

    @Query("""
            SELECT new tn.esprit.tpautoloc.web.dto.EmployeRoleStatsDTO(
                e.role, COUNT(e)
            )
            FROM Employe e
            GROUP BY e.role
            ORDER BY COUNT(e) DESC
            """)
    List<EmployeRoleStatsDTO> statistiquesParRole();
}
