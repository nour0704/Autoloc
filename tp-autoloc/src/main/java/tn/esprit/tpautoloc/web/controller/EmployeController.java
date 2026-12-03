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
import tn.esprit.tpautoloc.domain.enums.RoleEmploye;
import tn.esprit.tpautoloc.service.IEmployeService;
import tn.esprit.tpautoloc.web.dto.EmployeDTO;
import tn.esprit.tpautoloc.web.dto.EmployeRoleStatsDTO;

import java.util.List;

@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
@Tag(name = "Employes", description = "Gestion des employés")
public class EmployeController {

    private final IEmployeService employeService;

    @Operation(summary = "Lister tous les employés")
    @ApiResponse(responseCode = "200", description = "Liste des employés récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<EmployeDTO>> findAll() {
        return ResponseEntity.ok(employeService.findAll());
    }

    @Operation(summary = "Consulter un employé par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employé trouvé"),
            @ApiResponse(responseCode = "404", description = "Employé introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EmployeDTO> findById(@Parameter(description = "Identifiant de l'employé") @PathVariable Long id) {
        return ResponseEntity.ok(employeService.findById(id));
    }

    @Operation(summary = "Créer un nouvel employé")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employé créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Nom obligatoire vide ou identifiant déjà fourni")
    })
    @PostMapping
    public ResponseEntity<EmployeDTO> creer(@Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeService.creer(dto));
    }

    @Operation(summary = "Modifier un employé existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employé modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Employé introuvable"),
            @ApiResponse(responseCode = "400", description = "Nom obligatoire vide")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EmployeDTO> update(@Parameter(description = "Identifiant de l'employé") @PathVariable Long id,
                                             @Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity.ok(employeService.update(id, dto));
    }

    @Operation(summary = "Supprimer un employé")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Employé supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Employé introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@Parameter(description = "Identifiant de l'employé") @PathVariable Long id) {
        employeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Affecter un employé à une agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employé affecté à l'agence avec succès"),
            @ApiResponse(responseCode = "404", description = "Employé ou agence introuvable")
    })
    @PutMapping("/{employeId}/affecter-agence/{agenceId}")
    public ResponseEntity<EmployeDTO> affecterEmployeAAgence(
            @Parameter(description = "Identifiant de l'employé") @PathVariable Long employeId,
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long agenceId) {
        return ResponseEntity.ok(employeService.affecterEmployeAAgence(employeId, agenceId));
    }

    @Operation(summary = "Désaffecter un employé de son agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employé désaffecté avec succès"),
            @ApiResponse(responseCode = "404", description = "Employé introuvable")
    })
    @PutMapping("/{employeId}/desaffecter-agence")
    public ResponseEntity<EmployeDTO> desaffecterEmployeDeAgence(
            @Parameter(description = "Identifiant de l'employé") @PathVariable Long employeId) {
        return ResponseEntity.ok(employeService.desaffecterEmployeDeAgence(employeId));
    }

    @Operation(summary = "Rechercher des employés par nom (Query Method)")
    @GetMapping("/recherche")
    public ResponseEntity<List<EmployeDTO>> findByNomContaining(@RequestParam String nom) {
        return ResponseEntity.ok(employeService.findByNomContaining(nom));
    }

    @Operation(summary = "Rechercher des employés par agence et rôle (JPQL)")
    @GetMapping("/agence/{agenceId}/role/{role}")
    public ResponseEntity<List<EmployeDTO>> rechercherParAgenceEtRole(
            @PathVariable Long agenceId,
            @PathVariable RoleEmploye role) {
        return ResponseEntity.ok(employeService.rechercherParAgenceEtRole(agenceId, role));
    }

    @Operation(summary = "Statistiques des employés par rôle (JPQL)")
    @GetMapping("/stats/par-role")
    public ResponseEntity<List<EmployeRoleStatsDTO>> statistiquesParRole() {
        return ResponseEntity.ok(employeService.statistiquesParRole());
    }

    @Operation(summary = "Rechercher des employés par nom d'agence (Query Method)")
    @GetMapping("/agence-nom")
    public ResponseEntity<List<EmployeDTO>> findByAgenceNom(@RequestParam String nomAgence) {
        return ResponseEntity.ok(employeService.findByAgenceNom(nomAgence));
    }
}
