package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.AgenceDTO;
import tn.esprit.tpautoloc.web.dto.AgenceStatsDTO;

import java.util.List;

public interface IAgenceService {
    AgenceDTO creer(AgenceDTO dto);
    default AgenceDTO create(AgenceDTO dto) {
        return creer(dto);
    }

    AgenceDTO obtenirParId(Long id);
    default AgenceDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<AgenceDTO> listerToutes();
    default List<AgenceDTO> findAll() {
        return listerToutes();
    }

    AgenceDTO update(Long id, AgenceDTO dto);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    List<AgenceDTO> rechercherParMotCle(String keyword);
    List<AgenceStatsDTO> statistiquesAgences();
    AgenceDTO findByVille(String ville);
    AgenceDTO findByNomContaining(String nom);

    void testerExceptionAOP();
}
