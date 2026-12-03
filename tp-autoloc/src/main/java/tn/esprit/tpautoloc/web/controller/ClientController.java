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
import tn.esprit.tpautoloc.service.IClientService;
import tn.esprit.tpautoloc.web.dto.ClientDTO;

import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Gestion des clients")
public class ClientController {

    private final IClientService clientService;

    @Operation(summary = "Lister tous les clients")
    @ApiResponse(responseCode = "200", description = "Liste des clients récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<ClientDTO>> findAll() {
        return ResponseEntity.ok(clientService.findAll());
    }

    @Operation(summary = "Consulter un client par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client trouvé"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ClientDTO> findById(@Parameter(description = "Identifiant du client") @PathVariable Long id) {
        return ResponseEntity.ok(clientService.findById(id));
    }

    @Operation(summary = "Créer un nouveau client")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Client créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Nom ou email vide, ou identifiant déjà fourni")
    })
    @PostMapping
    public ResponseEntity<ClientDTO> creer(@Valid @RequestBody ClientDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientService.creer(dto));
    }

    @Operation(summary = "Modifier un client existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Client introuvable"),
            @ApiResponse(responseCode = "400", description = "Nom ou email vide")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ClientDTO> update(@Parameter(description = "Identifiant du client") @PathVariable Long id,
                                            @Valid @RequestBody ClientDTO dto) {
        return ResponseEntity.ok(clientService.update(id, dto));
    }

    @Operation(summary = "Supprimer un client")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Client supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@Parameter(description = "Identifiant du client") @PathVariable Long id) {
        clientService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Rechercher un client par email (Query Method)")
    @GetMapping("/email")
    public ResponseEntity<ClientDTO> findByEmail(@RequestParam String email) {
        return ResponseEntity.ok(clientService.findByEmail(email));
    }

    @Operation(summary = "Rechercher des clients par mot-clé (JPQL)")
    @GetMapping("/recherche")
    public ResponseEntity<List<ClientDTO>> rechercherClients(@RequestParam String keyword) {
        return ResponseEntity.ok(clientService.rechercherClients(keyword));
    }

    @Operation(summary = "Rechercher un client par numéro de permis (Query Method)")
    @GetMapping("/permis")
    public ResponseEntity<ClientDTO> findByNumPermis(@RequestParam String numPermis) {
        return ResponseEntity.ok(clientService.findByNumPermis(numPermis));
    }

    @Operation(summary = "Rechercher des clients par nom contenant (Query Method)")
    @GetMapping("/nom")
    public ResponseEntity<List<ClientDTO>> findByNomContaining(@RequestParam String nom) {
        return ResponseEntity.ok(clientService.findByNomContaining(nom));
    }

    @Operation(summary = "Vérifier l'existence d'un client par email (Query Method)")
    @GetMapping("/exists-email")
    public ResponseEntity<Boolean> existsByEmail(@RequestParam String email) {
        return ResponseEntity.ok(clientService.existsByEmail(email));
    }
}
