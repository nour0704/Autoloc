package tn.esprit.tpautoloc.web.dto;

import tn.esprit.tpautoloc.domain.enums.RoleEmploye;

public record EmployeRoleStatsDTO(RoleEmploye role, Long nombreEmployes) {
}
