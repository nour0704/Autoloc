package tn.esprit.tpautoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpautoloc.service.IMaintenanceService;
import tn.esprit.tpautoloc.web.dto.MaintenanceDTO;
import tn.esprit.tpautoloc.web.dto.MaintenanceVehiculeStatsDTO;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
@Tag(name = "Maintenances", description = "Gestion des opérations de maintenance")
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;

    @Operation(summary = "Lister toutes les maintenances")
    @ApiResponse(responseCode = "200", description = "Liste des maintenances récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<MaintenanceDTO>> findAll() {
        return ResponseEntity.ok(maintenanceService.findAll());
    }

    @Operation(summary = "Consulter une maintenance par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance trouvée"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceDTO> findById(@Parameter(description = "Identifiant de la maintenance") @PathVariable Long id) {
        return ResponseEntity.ok(maintenanceService.findById(id));
    }

    @Operation(summary = "Créer une nouvelle maintenance")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Maintenance créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà fourni")
    })
    @PostMapping
    public ResponseEntity<MaintenanceDTO> creer(@Valid @RequestBody MaintenanceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(maintenanceService.creer(dto));
    }

    @Operation(summary = "Modifier une maintenance existante")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance modifiée avec succès"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceDTO> update(@Parameter(description = "Identifiant de la maintenance") @PathVariable Long id,
                                                 @Valid @RequestBody MaintenanceDTO dto) {
        return ResponseEntity.ok(maintenanceService.update(id, dto));
    }

    @Operation(summary = "Supprimer une maintenance")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Maintenance supprimée avec succès"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@Parameter(description = "Identifiant de la maintenance") @PathVariable Long id) {
        maintenanceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Lister les maintenances d'un véhicule (Query Method)")
    @GetMapping("/vehicule/{vehiculeId}")
    public ResponseEntity<List<MaintenanceDTO>> findByVehiculeId(@PathVariable Long vehiculeId) {
        return ResponseEntity.ok(maintenanceService.findByVehiculeId(vehiculeId));
    }

    @Operation(summary = "Lister les maintenances en cours (JPQL)")
    @GetMapping("/en-cours")
    public ResponseEntity<List<MaintenanceDTO>> trouverMaintenancesEnCours() {
        return ResponseEntity.ok(maintenanceService.trouverMaintenancesEnCours(LocalDate.now()));
    }

    @Operation(summary = "Statistiques des maintenances par véhicule (JPQL)")
    @GetMapping("/stats/par-vehicule")
    public ResponseEntity<List<MaintenanceVehiculeStatsDTO>> statistiquesParVehicule() {
        return ResponseEntity.ok(maintenanceService.statistiquesParVehicule());
    }
}
