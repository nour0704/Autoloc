package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.tpautoloc.web.dto.ContratDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IContratService {
    ContratDTO creer(ContratDTO dto);
    default ContratDTO create(ContratDTO dto) {
        return creer(dto);
    }

    ContratDTO obtenirParId(Long id);
    default ContratDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<ContratDTO> listerToutes();
    default List<ContratDTO> findAll() {
        return listerToutes();
    }

    ContratDTO update(Long id, ContratDTO dto);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();
    List<ContratDTO> findByValide(boolean valide);
    List<ContratDTO> findByMontantTotalGreaterThan(BigDecimal montant);
    List<ContratDTO> trouverContratsAEcheanceProche(LocalDate aujourdhui, LocalDate dateLimite);
}
