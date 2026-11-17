package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.VehiculeDTO;

import java.util.List;

public interface IVehiculeService {
    VehiculeDTO creer(VehiculeDTO dto);
    default VehiculeDTO create(VehiculeDTO dto) {
        return creer(dto);
    }

    VehiculeDTO obtenirParId(Long id);
    default VehiculeDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<VehiculeDTO> listerToutes();
    default List<VehiculeDTO> findAll() {
        return listerToutes();
    }

    VehiculeDTO update(Long id, VehiculeDTO dto);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    VehiculeDTO affecterVehiculeAAgence(Long vehiculeId, Long agenceId);
    VehiculeDTO desaffecterVehiculeDeAgence(Long vehiculeId);
}
