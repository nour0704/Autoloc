package tn.esprit.tpautoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.service.IVehiculeService;
import tn.esprit.tpautoloc.web.dto.VehiculeDTO;
import tn.esprit.tpautoloc.web.dto.VehiculeStatutStatsDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion du parc de véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<VehiculeDTO>> findAll() {
        return ResponseEntity.ok(vehiculeService.findAll());
    }

    @Operation(summary = "Consulter un véhicule par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<VehiculeDTO> findById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return ResponseEntity.ok(vehiculeService.findById(id));
    }

    @Operation(summary = "Créer un nouveau véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Valeur numérique négative ou identifiant déjà fourni")
    })
    @PostMapping
    public ResponseEntity<VehiculeDTO> creer(@Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehiculeService.creer(dto));
    }

    @Operation(summary = "Modifier un véhicule existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "400", description = "Valeur numérique négative")
    })
    @PutMapping("/{id}")
    public ResponseEntity<VehiculeDTO> update(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
                                              @Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.ok(vehiculeService.update(id, dto));
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Affecter un véhicule à une agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule affecté à l'agence avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou agence introuvable")
    })
    @PutMapping("/{vehiculeId}/affecter-agence/{agenceId}")
    public ResponseEntity<VehiculeDTO> affecterVehiculeAAgence(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long vehiculeId,
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long agenceId) {
        return ResponseEntity.ok(vehiculeService.affecterVehiculeAAgence(vehiculeId, agenceId));
    }

    @Operation(summary = "Désaffecter un véhicule de son agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule désaffecté avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @PutMapping("/{vehiculeId}/desaffecter-agence")
    public ResponseEntity<VehiculeDTO> desaffecterVehiculeDeAgence(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long vehiculeId) {
        return ResponseEntity.ok(vehiculeService.desaffecterVehiculeDeAgence(vehiculeId));
    }

    @Operation(summary = "Rechercher les véhicules par ville d'agence (Query Method)")
    @GetMapping("/ville")
    public ResponseEntity<List<VehiculeDTO>> findByAgenceVille(@RequestParam String ville) {
        return ResponseEntity.ok(vehiculeService.findByAgenceVille(ville));
    }

    @Operation(summary = "Rechercher les véhicules par ville et catégorie (Query Method)")
    @GetMapping("/recherche")
    public ResponseEntity<List<VehiculeDTO>> findByAgenceVilleAndCategorie(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie) {
        return ResponseEntity.ok(vehiculeService.findByAgenceVilleAndCategorie(ville, categorie));
    }

    @Operation(summary = "Rechercher les véhicules par statut avec pagination (Query Method)")
    @GetMapping({"/statut", "/recherche/statut"})
    public ResponseEntity<Page<VehiculeDTO>> findByStatut(
            @RequestParam StatutVehicule statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(vehiculeService.findByStatut(statut, PageRequest.of(page, size)));
    }

    @Operation(summary = "Rechercher les véhicules disponibles par ville, catégorie et période (JPQL)")
    @GetMapping("/disponibles")
    public ResponseEntity<List<VehiculeDTO>> rechercherDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(vehiculeService.rechercherVehiculesDisponibles(ville, categorie, dateDebut, dateFin));
    }

    @Operation(summary = "Véhicules dont la réservation est terminée et à libérer (JPQL)")
    @GetMapping("/a-liberer")
    public ResponseEntity<List<VehiculeDTO>> trouverVehiculesAReleaser() {
        return ResponseEntity.ok(vehiculeService.trouverVehiculesAReleaser(LocalDate.now()));
    }

    @Operation(summary = "Statistiques des véhicules par statut (JPQL)")
    @GetMapping("/stats/par-statut")
    public ResponseEntity<List<VehiculeStatutStatsDTO>> statistiquesParStatut() {
        return ResponseEntity.ok(vehiculeService.statistiquesParStatut());
    }

    @Operation(summary = "Véhicules par statut et agence (Query Method)")
    @GetMapping("/agence/{agenceId}/statut/{statut}")
    public ResponseEntity<List<VehiculeDTO>> findByStatutAndAgence(
            @PathVariable Long agenceId,
            @PathVariable StatutVehicule statut) {
        return ResponseEntity.ok(vehiculeService.findByStatutAndAgenceId(statut, agenceId));
    }

    @Operation(summary = "Vérifier le statut d'un véhicule (Query Method)")
    @GetMapping("/{id}/exists-statut")
    public ResponseEntity<Boolean> existsByIdAndStatut(
            @PathVariable Long id,
            @RequestParam StatutVehicule statut) {
        return ResponseEntity.ok(vehiculeService.existsByIdAndStatut(id, statut));
    }

    @Operation(summary = "Compter les véhicules par statut (Query Method)")
    @GetMapping("/count-statut")
    public ResponseEntity<Long> countByStatut(@RequestParam StatutVehicule statut) {
        return ResponseEntity.ok(vehiculeService.countByStatut(statut));
    }

    @Operation(summary = "Véhicules dont le tarif est inférieur à une valeur (Query Method)")
    @GetMapping("/tarif-max")
    public ResponseEntity<List<VehiculeDTO>> findByTarifLessThan(@RequestParam BigDecimal tarif) {
        return ResponseEntity.ok(vehiculeService.findByTarifLessThan(tarif));
    }

    @Operation(summary = "Véhicules dont le tarif est supérieur à une valeur (Query Method)")
    @GetMapping("/tarif-min")
    public ResponseEntity<List<VehiculeDTO>> findByTarifGreaterThan(@RequestParam BigDecimal tarif) {
        return ResponseEntity.ok(vehiculeService.findByTarifGreaterThan(tarif));
    }

    @Operation(summary = "Trier les véhicules par tarif journalier croissant (Query Method)")
    @GetMapping("/tries-tarif")
    public ResponseEntity<List<VehiculeDTO>> findAllOrderByTarifAsc() {
        return ResponseEntity.ok(vehiculeService.findAllOrderByTarifAsc());
    }

    @Operation(summary = "Tester l'aspect PerformanceAspect (Atelier 10)")
    @GetMapping("/test-performance")
    public ResponseEntity<String> testerPerformanceAOP() {
        long iterations = vehiculeService.testerPerformanceAOP();
        return ResponseEntity.ok("Test terminé. Nombre d'itérations : " + iterations);
    }
}
