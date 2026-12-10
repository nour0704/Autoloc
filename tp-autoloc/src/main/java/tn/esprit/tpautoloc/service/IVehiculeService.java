package tn.esprit.tpautoloc.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.web.dto.VehiculeDTO;
import tn.esprit.tpautoloc.web.dto.VehiculeStatutStatsDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    List<VehiculeDTO> findByAgenceVille(String ville);
    Page<VehiculeDTO> findByStatut(StatutVehicule statut, Pageable pageable);
    List<VehiculeDTO> findByAgenceVilleAndCategorie(String ville, CategorieVehicule categorie);
    List<VehiculeDTO> rechercherVehiculesDisponibles(String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);
    List<VehiculeDTO> trouverVehiculesAReleaser(LocalDate aujourdhui);
    List<VehiculeStatutStatsDTO> statistiquesParStatut();

    List<VehiculeDTO> findByStatutAndAgenceId(StatutVehicule statut, Long agenceId);
    boolean existsByIdAndStatut(Long vehiculeId, StatutVehicule statut);
    long countByStatut(StatutVehicule statut);
    List<VehiculeDTO> findByTarifLessThan(BigDecimal tarif);
    List<VehiculeDTO> findByTarifGreaterThan(BigDecimal tarif);
    List<VehiculeDTO> findAllOrderByTarifAsc();

    long testerPerformanceAOP();
}
