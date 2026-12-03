package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.MaintenanceDTO;
import tn.esprit.tpautoloc.web.dto.MaintenanceVehiculeStatsDTO;

import java.time.LocalDate;
import java.util.List;

public interface IMaintenanceService {
    MaintenanceDTO creer(MaintenanceDTO dto);
    default MaintenanceDTO create(MaintenanceDTO dto) {
        return creer(dto);
    }

    MaintenanceDTO obtenirParId(Long id);
    default MaintenanceDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<MaintenanceDTO> listerToutes();
    default List<MaintenanceDTO> findAll() {
        return listerToutes();
    }

    MaintenanceDTO update(Long id, MaintenanceDTO dto);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    List<MaintenanceDTO> findByVehiculeId(Long vehiculeId);
    List<MaintenanceDTO> trouverMaintenancesEnCours(LocalDate aujourdhui);
    List<MaintenanceVehiculeStatsDTO> statistiquesParVehicule();
}
