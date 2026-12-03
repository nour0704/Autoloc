package tn.esprit.tpautoloc.web.dto;

import tn.esprit.tpautoloc.domain.enums.ModePaiement;

import java.math.BigDecimal;

public record PaiementModeStatsDTO(ModePaiement modePaiement, Long nombrePaiements, BigDecimal montantTotal) {
}
