package tn.esprit.tpautoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpautoloc.service.IPaiementService;
import tn.esprit.tpautoloc.web.dto.PaiementDTO;
import tn.esprit.tpautoloc.web.dto.PaiementModeStatsDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
@Tag(name = "Paiements", description = "Gestion des paiements")
public class PaiementController {

    private final IPaiementService paiementService;

    @Operation(summary = "Enregistrer un paiement")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Paiement créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PostMapping
    public ResponseEntity<PaiementDTO> creer(@Valid @RequestBody PaiementDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paiementService.creer(dto));
    }

    @Operation(summary = "Lister tous les paiements")
    @ApiResponse(responseCode = "200", description = "Liste des paiements récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<PaiementDTO>> findAll() {
        return ResponseEntity.ok(paiementService.findAll());
    }

    @Operation(summary = "Consulter un paiement par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paiement trouvé"),
            @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PaiementDTO> findById(@Parameter(description = "Identifiant du paiement") @PathVariable Long id) {
        return ResponseEntity.ok(paiementService.findById(id));
    }

    @Operation(summary = "Lister les paiements d'un contrat (Query Method)")
    @GetMapping("/contrat/{contratId}")
    public ResponseEntity<List<PaiementDTO>> findByContratId(@PathVariable Long contratId) {
        return ResponseEntity.ok(paiementService.findByContratId(contratId));
    }

    @Operation(summary = "Lister les paiements sur une période (Query Method)")
    @GetMapping("/periode")
    public ResponseEntity<List<PaiementDTO>> findByDatePaiementBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(paiementService.findByDatePaiementBetween(debut, fin));
    }

    @Operation(summary = "Total payé pour un contrat (JPQL)")
    @GetMapping("/contrat/{contratId}/total")
    public ResponseEntity<BigDecimal> calculerTotalParContrat(@PathVariable Long contratId) {
        return ResponseEntity.ok(paiementService.calculerTotalParContrat(contratId));
    }

    @Operation(summary = "Statistiques des paiements par mode (JPQL)")
    @GetMapping("/stats/par-mode")
    public ResponseEntity<List<PaiementModeStatsDTO>> statistiquesParMode() {
        return ResponseEntity.ok(paiementService.statistiquesParMode());
    }
}
