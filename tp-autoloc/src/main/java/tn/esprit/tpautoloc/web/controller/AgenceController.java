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
import tn.esprit.tpautoloc.service.IAgenceService;
import tn.esprit.tpautoloc.web.dto.AgenceDTO;
import tn.esprit.tpautoloc.web.dto.AgenceStatsDTO;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences de location")
public class AgenceController {

    private final IAgenceService agenceService;

    @Operation(summary = "Lister toutes les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<AgenceDTO>> findAll() {
        return ResponseEntity.ok(agenceService.findAll());
    }

    @Operation(summary = "Consulter une agence par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agence trouvée"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<AgenceDTO> findById(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        return ResponseEntity.ok(agenceService.findById(id));
    }

    @Operation(summary = "Créer une nouvelle agence")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Agence créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Nom obligatoire vide ou identifiant déjà fourni")
    })
    @PostMapping
    public ResponseEntity<AgenceDTO> creer(@Valid @RequestBody AgenceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(agenceService.creer(dto));
    }

    @Operation(summary = "Modifier une agence existante")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agence modifiée avec succès"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable"),
            @ApiResponse(responseCode = "400", description = "Nom obligatoire vide")
    })
    @PutMapping("/{id}")
    public ResponseEntity<AgenceDTO> update(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id,
                                            @Valid @RequestBody AgenceDTO dto) {
        return ResponseEntity.ok(agenceService.update(id, dto));
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Agence supprimée avec succès"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        agenceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Rechercher des agences par mot-clé (JPQL)")
    @GetMapping("/recherche")
    public ResponseEntity<List<AgenceDTO>> rechercherParMotCle(@RequestParam String keyword) {
        return ResponseEntity.ok(agenceService.rechercherParMotCle(keyword));
    }

    @Operation(summary = "Statistiques par agence (JPQL)")
    @GetMapping("/stats")
    public ResponseEntity<List<AgenceStatsDTO>> statistiquesAgences() {
        return ResponseEntity.ok(agenceService.statistiquesAgences());
    }

    @Operation(summary = "Rechercher une agence par ville (Query Method)")
    @GetMapping("/ville")
    public ResponseEntity<AgenceDTO> findByVille(@RequestParam String ville) {
        return ResponseEntity.ok(agenceService.findByVille(ville));
    }

    @Operation(summary = "Rechercher une agence par nom contenant (Query Method)")
    @GetMapping("/nom")
    public ResponseEntity<AgenceDTO> findByNomContaining(@RequestParam String nom) {
        return ResponseEntity.ok(agenceService.findByNomContaining(nom));
    }

    @Operation(summary = "Tester l'aspect ExceptionHandlingAspect (Atelier 10)")
    @GetMapping("/test-exception")
    public ResponseEntity<Void> testerExceptionAOP() {
        agenceService.testerExceptionAOP();
        return ResponseEntity.noContent().build();
    }
}
