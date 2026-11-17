package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.PaiementDTO;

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
}
