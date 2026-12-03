package tn.esprit.tpautoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.Maintenance;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IMaintenanceRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.service.IMaintenanceService;
import tn.esprit.tpautoloc.web.dto.MaintenanceDTO;
import tn.esprit.tpautoloc.web.dto.MaintenanceVehiculeStatsDTO;
import tn.esprit.tpautoloc.web.mapper.MaintenanceMapper;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final MaintenanceMapper maintenanceMapper;

    @Override
    public MaintenanceDTO creer(MaintenanceDTO dto) {
        if (dto.getId() != null) {
            throw new IllegalArgumentException("Une nouvelle maintenance ne doit pas avoir d'identifiant");
        }
        if (dto.getDateDebut() != null && dto.getDateFin() != null &&
                dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        Maintenance maintenance = maintenanceMapper.toEntity(dto);
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", dto.getVehiculeId()));
            maintenance.setVehicule(vehicule);
        }
        Maintenance saved = maintenanceRepository.save(maintenance);
        return maintenanceMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceDTO obtenirParId(Long id) {
        Maintenance maintenance = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance introuvable", id));
        return maintenanceMapper.toDto(maintenance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceDTO> listerToutes() {
        return maintenanceRepository.findAll().stream()
                .map(maintenanceMapper::toDto)
                .toList();
    }

    @Override
    public MaintenanceDTO update(Long id, MaintenanceDTO dto) {
        Maintenance existant = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance introuvable", id));
        if (dto.getDateDebut() != null && dto.getDateFin() != null &&
                dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        existant.setDateDebut(dto.getDateDebut());
        existant.setDateFin(dto.getDateFin());
        existant.setDescription(dto.getDescription());
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", dto.getVehiculeId()));
            existant.setVehicule(vehicule);
        }
        Maintenance saved = maintenanceRepository.save(existant);
        return maintenanceMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance introuvable", id);
        }
        maintenanceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return maintenanceRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return maintenanceRepository.existsById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceDTO> findByVehiculeId(Long vehiculeId) {
        return maintenanceRepository.findByVehicule_IdVehicule(vehiculeId).stream()
                .map(maintenanceMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceDTO> trouverMaintenancesEnCours(LocalDate aujourdhui) {
        return maintenanceRepository.trouverMaintenancesEnCours(aujourdhui).stream()
                .map(maintenanceMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceVehiculeStatsDTO> statistiquesParVehicule() {
        return maintenanceRepository.statistiquesParVehicule();
    }
}
