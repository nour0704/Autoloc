package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.PaiementDTO;
import tn.esprit.tpautoloc.web.dto.PaiementModeStatsDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IPaiementService {
    PaiementDTO creer(PaiementDTO dto);

    PaiementDTO obtenirParId(Long id);
    default PaiementDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<PaiementDTO> listerToutes();
    default List<PaiementDTO> findAll() {
        return listerToutes();
    }

    long count();
    boolean existsById(Long id);

    List<PaiementDTO> findByContratId(Long contratId);
    List<PaiementDTO> findByDatePaiementBetween(LocalDate debut, LocalDate fin);
    BigDecimal calculerTotalParContrat(Long contratId);
    List<PaiementModeStatsDTO> statistiquesParMode();
}
