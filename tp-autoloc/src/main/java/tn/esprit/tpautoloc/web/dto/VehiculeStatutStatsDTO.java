package tn.esprit.tpautoloc.web.dto;

import tn.esprit.tpautoloc.domain.enums.StatutVehicule;

public record VehiculeStatutStatsDTO(StatutVehicule statut, Long nombreVehicules) {
}
