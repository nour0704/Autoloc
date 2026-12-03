package tn.esprit.tpautoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.Contrat;
import tn.esprit.tpautoloc.domain.Paiement;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IContratRepository;
import tn.esprit.tpautoloc.repository.IPaiementRepository;
import tn.esprit.tpautoloc.service.IPaiementService;
import tn.esprit.tpautoloc.web.dto.PaiementDTO;
import tn.esprit.tpautoloc.web.dto.PaiementModeStatsDTO;
import tn.esprit.tpautoloc.web.mapper.PaiementMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaiementServiceImpl implements IPaiementService {

    private final IPaiementRepository paiementRepository;
    private final IContratRepository contratRepository;
    private final PaiementMapper paiementMapper;

    @Override
    @Transactional
    public PaiementDTO creer(PaiementDTO dto) {
        Paiement paiement = paiementMapper.toEntity(dto);
        if (dto.getContratId() != null) {
            Contrat contrat = contratRepository.findById(dto.getContratId())
                    .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable", dto.getContratId()));
            paiement.setContrat(contrat);
        }
        if (paiement.getDatePaiement() == null) {
            paiement.setDatePaiement(LocalDate.now());
        }
        Paiement saved = paiementRepository.save(paiement);
        return paiementMapper.toDto(saved);
    }

    @Override
    public PaiementDTO obtenirParId(Long id) {
        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable", id));
        return paiementMapper.toDto(paiement);
    }

    @Override
    public List<PaiementDTO> listerToutes() {
        return paiementRepository.findAll().stream()
                .map(paiementMapper::toDto)
                .toList();
    }

    @Override
    public long count() {
        return paiementRepository.count();
    }

    @Override
    public boolean existsById(Long id) {
        return paiementRepository.existsById(id);
    }

    @Override
    public List<PaiementDTO> findByContratId(Long contratId) {
        return paiementRepository.findByContrat_IdContrat(contratId).stream()
                .map(paiementMapper::toDto)
                .toList();
    }

    @Override
    public List<PaiementDTO> findByDatePaiementBetween(LocalDate debut, LocalDate fin) {
        return paiementRepository.findByDatePaiementBetween(debut, fin).stream()
                .map(paiementMapper::toDto)
                .toList();
    }

    @Override
    public BigDecimal calculerTotalParContrat(Long contratId) {
        return paiementRepository.calculerTotalParContrat(contratId);
    }

    @Override
    public List<PaiementModeStatsDTO> statistiquesParMode() {
        return paiementRepository.statistiquesParMode();
    }
}
