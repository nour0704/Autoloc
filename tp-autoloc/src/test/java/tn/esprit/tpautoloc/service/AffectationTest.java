package tn.esprit.tpautoloc.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.RoleEmploye;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IAgenceRepository;
import tn.esprit.tpautoloc.repository.IEmployeRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.web.dto.AgenceDTO;
import tn.esprit.tpautoloc.web.dto.EmployeDTO;
import tn.esprit.tpautoloc.web.dto.VehiculeDTO;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AffectationTest {

    @Autowired
    private IVehiculeService vehiculeService;

    @Autowired
    private IEmployeService employeService;

    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IEmployeRepository employeRepository;

    @Autowired
    private IAgenceRepository agenceRepository;

    @Test
    @DisplayName("Partie 1: Affecter un véhicule à une agence existante")
    void testAffecterVehiculeAAgence() {
        AgenceDTO agence = agenceService.creer(AgenceDTO.builder()
                .nom("Agence Lac 2")
                .ville("Tunis")
                .adresse("Les Berges du Lac 2")
                .telephone("+216 71 111 222")
                .build());

        VehiculeDTO vehicule = vehiculeService.creer(VehiculeDTO.builder()
                .immatriculation("999-TN-999")
                .marque("Toyota")
                .modele("Yaris")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("90.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .build());

        vehiculeService.affecterVehiculeAAgence(vehicule.getId(), agence.getId());

        VehiculeDTO updated = vehiculeService.findById(vehicule.getId());
        assertEquals(agence.getId(), updated.getAgenceId());

        var entity = vehiculeRepository.findById(vehicule.getId()).orElseThrow();
        assertNotNull(entity.getAgence());
        assertEquals(agence.getId(), entity.getAgence().getIdAgence());
    }

    @Test
    @DisplayName("Partie 1: Affecter avec identifiant véhicule ou agence inexistant")
    void testAffecterVehiculeIdsInexistants() {
        AgenceDTO agence = agenceService.creer(AgenceDTO.builder()
                .nom("Agence Marsa")
                .ville("Tunis")
                .build());

        assertThrows(ResourceNotFoundException.class, () ->
                vehiculeService.affecterVehiculeAAgence(999999L, agence.getId()));

        VehiculeDTO vehicule = vehiculeService.creer(VehiculeDTO.builder()
                .immatriculation("888-TN-888")
                .marque("Clio")
                .modele("Renault")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("80.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .build());

        assertThrows(ResourceNotFoundException.class, () ->
                vehiculeService.affecterVehiculeAAgence(vehicule.getId(), 888888L));
    }

    @Test
    @DisplayName("Partie 1: Transférer un véhicule d'une agence vers une autre")
    void testTransfertVehiculeAutreAgence() {
        AgenceDTO agenceA = agenceService.creer(AgenceDTO.builder()
                .nom("Agence Centre Ville")
                .ville("Tunis")
                .build());
        AgenceDTO agenceB = agenceService.creer(AgenceDTO.builder()
                .nom("Agence Ennasr")
                .ville("Ariana")
                .build());

        VehiculeDTO vehicule = vehiculeService.creer(VehiculeDTO.builder()
                .immatriculation("777-TN-777")
                .marque("Peugeot")
                .modele("208")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("85.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .build());

        vehiculeService.affecterVehiculeAAgence(vehicule.getId(), agenceA.getId());
        assertEquals(agenceA.getId(), vehiculeService.findById(vehicule.getId()).getAgenceId());

        vehiculeService.affecterVehiculeAAgence(vehicule.getId(), agenceB.getId());
        assertEquals(agenceB.getId(), vehiculeService.findById(vehicule.getId()).getAgenceId());
    }

    @Test
    @DisplayName("Partie 1: Désaffecter un véhicule et vérifier la clé étrangère en BD")
    void testDesaffecterVehicule() {
        AgenceDTO agence = agenceService.creer(AgenceDTO.builder()
                .nom("Agence Sousse")
                .ville("Sousse")
                .build());

        VehiculeDTO vehicule = vehiculeService.creer(VehiculeDTO.builder()
                .immatriculation("666-TN-666")
                .marque("Kia")
                .modele("Rio")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("75.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .build());

        vehiculeService.affecterVehiculeAAgence(vehicule.getId(), agence.getId());
        assertNotNull(vehiculeService.findById(vehicule.getId()).getAgenceId());

        vehiculeService.desaffecterVehiculeDeAgence(vehicule.getId());

        assertNull(vehiculeService.findById(vehicule.getId()).getAgenceId());
        var entity = vehiculeRepository.findById(vehicule.getId()).orElseThrow();
        assertNull(entity.getAgence());
    }

    @Test
    @DisplayName("Partie 1: Affecter et désaffecter un employé à une agence")
    void testAffecterEtDesaffecterEmploye() {
        AgenceDTO agence = agenceService.creer(AgenceDTO.builder()
                .nom("Agence Sfax")
                .ville("Sfax")
                .build());

        EmployeDTO employe = employeService.creer(EmployeDTO.builder()
                .nom("Gharbi")
                .prenom("Karim")
                .role(RoleEmploye.AGENT)
                .build());

        // Affectation
        employeService.affecterEmployeAAgence(employe.getId(), agence.getId());
        assertEquals(agence.getId(), employeService.findById(employe.getId()).getAgenceId());

        var entity = employeRepository.findById(employe.getId()).orElseThrow();
        assertNotNull(entity.getAgence());
        assertEquals(agence.getId(), entity.getAgence().getIdAgence());

        // Erreurs IDs inexistants
        assertThrows(ResourceNotFoundException.class, () ->
                employeService.affecterEmployeAAgence(999999L, agence.getId()));
        assertThrows(ResourceNotFoundException.class, () ->
                employeService.affecterEmployeAAgence(employe.getId(), 888888L));

        // Désaffectation
        employeService.desaffecterEmployeDeAgence(employe.getId());
        assertNull(employeService.findById(employe.getId()).getAgenceId());
        var entityApresDesaffectation = employeRepository.findById(employe.getId()).orElseThrow();
        assertNull(entityApresDesaffectation.getAgence());
    }
}
