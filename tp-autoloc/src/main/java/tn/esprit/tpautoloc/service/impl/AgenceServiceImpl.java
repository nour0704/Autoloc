package tn.esprit.tpautoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.Agence;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IAgenceRepository;
import tn.esprit.tpautoloc.service.IAgenceService;
import tn.esprit.tpautoloc.web.dto.AgenceDTO;
import tn.esprit.tpautoloc.web.dto.AgenceStatsDTO;
import tn.esprit.tpautoloc.web.mapper.AgenceMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    public AgenceDTO creer(AgenceDTO dto) {
        if (dto.getId() != null) {
            throw new IllegalArgumentException("Une nouvelle agence ne doit pas avoir d'identifiant");
        }
        if (dto.getNom() == null || dto.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'agence est obligatoire");
        }
        Agence agence = agenceMapper.toEntity(dto);
        Agence saved = agenceRepository.save(agence);
        return agenceMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDTO obtenirParId(Long id) {
        Agence agence = agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable, id=" + id));
        return agenceMapper.toDto(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> listerToutes() {
        return agenceRepository.findAll().stream()
                .map(agenceMapper::toDto)
                .toList();
    }

    @Override
    public AgenceDTO update(Long id, AgenceDTO dto) {
        Agence existant = agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
        if (dto.getNom() == null || dto.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'agence est obligatoire");
        }
        existant.setNom(dto.getNom());
        existant.setVille(dto.getVille());
        existant.setAdresse(dto.getAdresse());
        existant.setTelephone(dto.getTelephone());
        Agence saved = agenceRepository.save(existant);
        return agenceMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return agenceRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return agenceRepository.existsById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> rechercherParMotCle(String keyword) {
        return agenceRepository.rechercherParMotCle(keyword).stream()
                .map(agenceMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceStatsDTO> statistiquesAgences() {
        return agenceRepository.statistiquesAgences();
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDTO findByVille(String ville) {
        return agenceRepository.findByVille(ville)
                .map(agenceMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable dans la ville : " + ville));
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDTO findByNomContaining(String nom) {
        return agenceRepository.findByNomContaining(nom)
                .map(agenceMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable contenant : " + nom));
    }

    @Override
    public void testerExceptionAOP() {
        throw new IllegalStateException("Exception volontaire pour tester ExceptionHandlingAspect");
    }
}
