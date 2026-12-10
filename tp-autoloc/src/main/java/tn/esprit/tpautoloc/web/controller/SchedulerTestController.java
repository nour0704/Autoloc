package tn.esprit.tpautoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.tpautoloc.scheduler.ContratEcheanceScheduler;
import tn.esprit.tpautoloc.scheduler.VehiculeReleaseScheduler;

@RestController
@RequestMapping("/test/scheduler")
@RequiredArgsConstructor
@Tag(name = "Scheduler Test", description = "Déclenchement manuel des traitements automatiques (Atelier 9)")
public class SchedulerTestController {

    private final ContratEcheanceScheduler contratScheduler;
    private final VehiculeReleaseScheduler vehiculeScheduler;

    @Operation(summary = "Déclencher la détection des contrats proches de l'échéance")
    @PostMapping("/contrats-echeance")
    public ResponseEntity<String> testerEcheances() {
        contratScheduler.alerterContratsAEcheance();
        return ResponseEntity.ok("Traitement execute. Verifier les logs.");
    }

    @Operation(summary = "Déclencher la libération automatique des véhicules")
    @PostMapping("/liberation-vehicules")
    public ResponseEntity<String> testerLiberation() {
        vehiculeScheduler.libererVehicules();
        return ResponseEntity.ok("Traitement execute. Verifier les logs.");
    }
}
