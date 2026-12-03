package tn.esprit.tpautoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.service.IContratService;
import tn.esprit.tpautoloc.service.IReservationService;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;
import tn.esprit.tpautoloc.web.dto.ReservationResponseDTO;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;
import tn.esprit.tpautoloc.web.validator.ReservationRequestValidator;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Gestion des réservations")
public class ReservationController {

    private final IReservationService reservationService;
    private final IContratService contratService;
    private final ReservationRequestValidator reservationRequestValidator;

    @Operation(summary = "Lister toutes les réservations")
    @ApiResponse(responseCode = "200", description = "Liste des réservations récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<ReservationResponseDTO>> findAll() {
        return ResponseEntity.ok(reservationService.findAll());
    }

    @Operation(summary = "Consulter une réservation par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> findById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        return ResponseEntity.ok(reservationService.findById(id));
    }

    @Operation(summary = "Créer une nouvelle réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PostMapping
    public ResponseEntity<?> creer(
            @Valid @RequestBody ReservationRequestDTO dto,
            BindingResult result) {
        reservationRequestValidator.validate(dto, result);
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(
                    result.getFieldErrors().stream()
                            .map(error -> error.getField() + " : " + error.getDefaultMessage())
                            .toList()
            );
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.creer(dto));
    }

    @Operation(summary = "Modifier une réservation existante")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation modifiée avec succès"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "Identifiant de la réservation") @PathVariable Long id,
            @Valid @RequestBody ReservationRequestDTO dto,
            BindingResult result) {
        reservationRequestValidator.validate(dto, result);
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(
                    result.getFieldErrors().stream()
                            .map(error -> error.getField() + " : " + error.getDefaultMessage())
                            .toList()
            );
        }
        return ResponseEntity.ok(reservationService.update(id, dto));
    }

    @Operation(summary = "Supprimer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Réservation supprimée avec succès"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        reservationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Top clients par nombre de réservations (JPQL)")
    @GetMapping("/top-clients")
    public ResponseEntity<List<TopClientDTO>> topClients(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(reservationService.topClients(PageRequest.of(0, limit)));
    }

    @Operation(summary = "Chiffre d'affaires par agence (JPQL)")
    @GetMapping({"/chiffre-affaires-agences", "/chiffre-affaires/agences"})
    public ResponseEntity<List<ChiffreAffaireAgenceDTO>> chiffreAffaireParAgence() {
        return ResponseEntity.ok(contratService.chiffreAffaireParAgence());
    }

    @Operation(summary = "Réservations d'un client (Query Method)")
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<ReservationResponseDTO>> findByClientId(@PathVariable Long clientId) {
        return ResponseEntity.ok(reservationService.findByClientId(clientId));
    }

    @Operation(summary = "Réservations par statut (Query Method)")
    @GetMapping("/statut")
    public ResponseEntity<List<ReservationResponseDTO>> findByStatut(@RequestParam StatutReservation statut) {
        return ResponseEntity.ok(reservationService.findByStatut(statut));
    }

    @Operation(summary = "Réservations dont la date de début est dans un intervalle (Query Method)")
    @GetMapping("/periode")
    public ResponseEntity<List<ReservationResponseDTO>> findByDateDebutBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(reservationService.findByDateDebutBetween(debut, fin));
    }

    @Operation(summary = "Réservations se terminant après une date (Query Method)")
    @GetMapping("/apres-date")
    public ResponseEntity<List<ReservationResponseDTO>> findByDateFinAfter(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reservationService.findByDateFinAfter(date));
    }

    @Operation(summary = "Réservations par statut et agence (Query Method)")
    @GetMapping("/agence/{agenceId}/statut/{statut}")
    public ResponseEntity<List<ReservationResponseDTO>> findByStatutAndAgenceId(
            @PathVariable Long agenceId,
            @PathVariable StatutReservation statut) {
        return ResponseEntity.ok(reservationService.findByStatutAndAgenceId(statut, agenceId));
    }

    @Operation(summary = "Vérifier si un véhicule a une réservation pour un statut (Query Method)")
    @GetMapping("/vehicule/{vehiculeId}/exists-statut")
    public ResponseEntity<Boolean> existsByVehiculeIdAndStatut(
            @PathVariable Long vehiculeId,
            @RequestParam StatutReservation statut) {
        return ResponseEntity.ok(reservationService.existsByVehiculeIdAndStatut(vehiculeId, statut));
    }
}
