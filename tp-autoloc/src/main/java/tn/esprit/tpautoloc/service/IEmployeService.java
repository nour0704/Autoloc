package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.domain.enums.RoleEmploye;
import tn.esprit.tpautoloc.web.dto.EmployeDTO;
import tn.esprit.tpautoloc.web.dto.EmployeRoleStatsDTO;

import java.util.List;

public interface IEmployeService {
    EmployeDTO creer(EmployeDTO dto);
    default EmployeDTO create(EmployeDTO dto) {
        return creer(dto);
    }

    EmployeDTO obtenirParId(Long id);
    default EmployeDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<EmployeDTO> listerToutes();
    default List<EmployeDTO> findAll() {
        return listerToutes();
    }

    EmployeDTO update(Long id, EmployeDTO dto);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    EmployeDTO affecterEmployeAAgence(Long employeId, Long agenceId);
    EmployeDTO desaffecterEmployeDeAgence(Long employeId);

    List<EmployeDTO> findByNomContaining(String nom);
    List<EmployeDTO> rechercherParAgenceEtRole(Long agenceId, RoleEmploye role);
    List<EmployeRoleStatsDTO> statistiquesParRole();
    List<EmployeDTO> findByAgenceNom(String nomAgence);
}
