package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.EquipementDTO;
import tn.esprit.tpautoloc.web.dto.EquipementUsageStatsDTO;

import java.util.List;

public interface IEquipementService {
    EquipementDTO creer(EquipementDTO dto);
    default EquipementDTO create(EquipementDTO dto) {
        return creer(dto);
    }

    EquipementDTO obtenirParId(Long id);
    default EquipementDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<EquipementDTO> listerToutes();
    default List<EquipementDTO> findAll() {
        return listerToutes();
    }

    EquipementDTO update(Long id, EquipementDTO dto);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    List<EquipementDTO> rechercherParLibelle(String libelle);
    List<EquipementUsageStatsDTO> statistiquesUtilisation();
}
