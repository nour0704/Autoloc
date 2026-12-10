package tn.esprit.tpautoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.Agence;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IAgenceRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.service.IVehiculeService;
import tn.esprit.tpautoloc.web.dto.VehiculeDTO;
import tn.esprit.tpautoloc.web.dto.VehiculeStatutStatsDTO;
import tn.esprit.tpautoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeDTO creer(VehiculeDTO dto) {
        if (dto.getId() != null) {
            throw new IllegalArgumentException("Un nouveau véhicule ne doit pas avoir d'identifiant");
        }
        if (dto.getTarifJournalier() != null && dto.getTarifJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le tarif journalier ne peut pas être négatif");
        }
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable", dto.getAgenceId()));
            vehicule.setAgence(agence);
        }
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO obtenirParId(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> listerToutes() {
        return vehiculeRepository.findAll().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    public VehiculeDTO update(Long id, VehiculeDTO dto) {
        Vehicule existant = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", id));
        if (dto.getTarifJournalier() != null && dto.getTarifJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le tarif journalier ne peut pas être négatif");
        }
        existant.setImmatriculation(dto.getImmatriculation());
        existant.setMarque(dto.getMarque());
        existant.setModele(dto.getModele());
        existant.setCategorie(dto.getCategorie());
        existant.setTarifJournalier(dto.getTarifJournalier());
        existant.setStatut(dto.getStatut());
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable", dto.getAgenceId()));
            existant.setAgence(agence);
        }
        Vehicule saved = vehiculeRepository.save(existant);
        return vehiculeMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Véhicule introuvable", id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return vehiculeRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return vehiculeRepository.existsById(id);
    }

    @Override
    public VehiculeDTO affecterVehiculeAAgence(Long vehiculeId, Long agenceId) {
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", vehiculeId));
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable", agenceId));
        vehicule.setAgence(agence);
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    @Override
    public VehiculeDTO desaffecterVehiculeDeAgence(Long vehiculeId) {
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", vehiculeId));
        vehicule.setAgence(null);
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByAgenceVille(String ville) {
        return vehiculeRepository.findByAgenceVille(ville).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculeDTO> findByStatut(StatutVehicule statut, Pageable pageable) {
        return vehiculeRepository.findByStatut(statut, pageable)
                .map(vehiculeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByAgenceVilleAndCategorie(String ville, CategorieVehicule categorie) {
        return vehiculeRepository.findByAgence_VilleAndCategorie(ville, categorie).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> rechercherVehiculesDisponibles(String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin) {
        return vehiculeRepository.rechercherVehiculesDisponibles(ville, categorie, dateDebut, dateFin).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> trouverVehiculesAReleaser(LocalDate aujourdhui) {
        return vehiculeRepository.trouverVehiculesAReleaser(aujourdhui).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeStatutStatsDTO> statistiquesParStatut() {
        return vehiculeRepository.statistiquesParStatut();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByStatutAndAgenceId(StatutVehicule statut, Long agenceId) {
        return vehiculeRepository.findByStatutAndAgence_IdAgence(statut, agenceId).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByIdAndStatut(Long vehiculeId, StatutVehicule statut) {
        return vehiculeRepository.existsByIdVehiculeAndStatut(vehiculeId, statut);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByTarifLessThan(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierLessThan(tarif).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByTarifGreaterThan(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThan(tarif).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAllOrderByTarifAsc() {
        return vehiculeRepository.findAllByOrderByTarifJournalierAsc().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    public long testerPerformanceAOP() {
        long debut = System.nanoTime();
        long compteur = 0;
        while (System.nanoTime() - debut < 1_500_000_000L) {
            compteur++;
        }
        return compteur;
    }
}
