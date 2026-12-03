package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Paiement;
import tn.esprit.tpautoloc.web.dto.PaiementModeStatsDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IPaiementRepository extends JpaRepository<Paiement, Long> {

    // --- Partie I : Exercice 6 (Query Methods) ---
    List<Paiement> findByContrat_IdContrat(Long contratId);

    List<Paiement> findByDatePaiementBetween(LocalDate debut, LocalDate fin);

    // --- Partie II : JPQL & Statistiques DTO ---
    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.contrat.idContrat = :contratId")
    BigDecimal calculerTotalParContrat(@Param("contratId") Long contratId);

    @Query("""
            SELECT new tn.esprit.tpautoloc.web.dto.PaiementModeStatsDTO(
                p.modePaiement, COUNT(p), SUM(p.montant)
            )
            FROM Paiement p
            GROUP BY p.modePaiement
            ORDER BY SUM(p.montant) DESC
            """)
    List<PaiementModeStatsDTO> statistiquesParMode();
}
