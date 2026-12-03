package tn.esprit.tpautoloc.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.*;
import tn.esprit.tpautoloc.domain.enums.*;
import tn.esprit.tpautoloc.exception.GlobalExceptionHandler;
import tn.esprit.tpautoloc.web.controller.*;
import tn.esprit.tpautoloc.web.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class Atelier8QueryMethodsAndJpqlTest {

    @Autowired
    private IVehiculeRepository vehiculeRepository;
    @Autowired
    private IClientRepository clientRepository;
    @Autowired
    private IReservationRepository reservationRepository;
    @Autowired
    private IEmployeRepository employeRepository;
    @Autowired
    private IAgenceRepository agenceRepository;
    @Autowired
    private IPaiementRepository paiementRepository;
    @Autowired
    private IContratRepository contratRepository;
    @Autowired
    private IEquipementRepository equipementRepository;
    @Autowired
    private IMaintenanceRepository maintenanceRepository;

    @Autowired
    private VehiculeController vehiculeController;
    @Autowired
    private ReservationController reservationController;
    @Autowired
    private AgenceController agenceController;
    @Autowired
    private ClientController clientController;
    @Autowired
    private EmployeController employeController;
    @Autowired
    private ContratController contratController;
    @Autowired
    private PaiementController paiementController;
    @Autowired
    private EquipementController equipementController;
    @Autowired
    private MaintenanceController maintenanceController;
    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    private MockMvc mockMvc;
    private Agence agenceTunis;
    private Agence agenceSousse;
    private Vehicule v1;
    private Vehicule v2;
    private Client c1;
    private Client c2;
    private Contrat contrat1;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        vehiculeController, reservationController,
                        agenceController, clientController, employeController,
                        contratController, paiementController, equipementController, maintenanceController)
                .setControllerAdvice(globalExceptionHandler)
                .build();

        agenceTunis = agenceRepository.save(Agence.builder()
                .nom("Agence_A8_Tunis_" + System.nanoTime())
                .ville("VilleTestA8_Tunis")
                .adresse("Lac 2")
                .telephone("+21671000001")
                .build());

        agenceSousse = agenceRepository.save(Agence.builder()
                .nom("Agence_A8_Sousse_" + System.nanoTime())
                .ville("VilleTestA8_Sousse")
                .adresse("Boulevard")
                .telephone("+21673000002")
                .build());

        v1 = vehiculeRepository.save(Vehicule.builder()
                .immatriculation("A8-111-" + System.nanoTime())
                .marque("BMW")
                .modele("320i")
                .categorie(CategorieVehicule.BERLINE)
                .tarifJournalier(new BigDecimal("180.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .agence(agenceTunis)
                .build());

        v2 = vehiculeRepository.save(Vehicule.builder()
                .immatriculation("A8-222-" + System.nanoTime())
                .marque("Peugeot")
                .modele("208")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("70.00"))
                .statut(StatutVehicule.LOUE)
                .agence(agenceSousse)
                .build());

        c1 = clientRepository.save(Client.builder()
                .nom("BenA8_One")
                .prenom("Ali")
                .email("ali.a8." + System.nanoTime() + "@test.com")
                .numPermis("PERMIS-A8-1-" + System.nanoTime())
                .build());

        c2 = clientRepository.save(Client.builder()
                .nom("BenA8_Two")
                .prenom("Sonia")
                .email("sonia.a8." + System.nanoTime() + "@test.com")
                .numPermis("PERMIS-A8-2-" + System.nanoTime())
                .build());

        contrat1 = contratRepository.save(Contrat.builder()
                .dateSignature(LocalDate.now())
                .montantTotal(new BigDecimal("540.00"))
                .valide(true)
                .build());

        reservationRepository.save(Reservation.builder()
                .client(c1)
                .vehicule(v1)
                .contrat(contrat1)
                .dateDebut(LocalDate.of(2026, 12, 10))
                .dateFin(LocalDate.of(2026, 12, 15))
                .statut(StatutReservation.CONFIRMEE)
                .build());

        reservationRepository.save(Reservation.builder()
                .client(c1)
                .vehicule(v2)
                .dateDebut(LocalDate.now().minusDays(5))
                .dateFin(LocalDate.now().minusDays(1))
                .statut(StatutReservation.CONFIRMEE)
                .build());

        employeRepository.save(Employe.builder()
                .nom("EmployeA8")
                .prenom("Karim")
                .role(RoleEmploye.AGENT)
                .agence(agenceTunis)
                .build());

        paiementRepository.save(Paiement.builder()
                .montant(new BigDecimal("200.00"))
                .datePaiement(LocalDate.now())
                .modePaiement(ModePaiement.CARTE)
                .contrat(contrat1)
                .build());
    }

    @Test
    @DisplayName("Partie I - Exercice 1 : Query Methods VehiculeRepository")
    void testVehiculeQueryMethods() {
        assertFalse(vehiculeRepository.findByAgenceVille("VilleTestA8_Tunis").isEmpty());
        assertTrue(vehiculeRepository.findByAgenceVille("VilleInexistante_XYZ").isEmpty());

        assertEquals(1, vehiculeRepository.findByStatutAndAgence_IdAgence(StatutVehicule.DISPONIBLE, agenceTunis.getIdAgence()).size());
        assertTrue(vehiculeRepository.findByStatutAndAgence_IdAgence(StatutVehicule.MAINTENANCE, agenceTunis.getIdAgence()).isEmpty());

        Page<Vehicule> page = vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE, PageRequest.of(0, 5));
        assertTrue(page.getTotalElements() >= 1);

        assertEquals(1, vehiculeRepository.findByAgence_VilleAndCategorie("VilleTestA8_Tunis", CategorieVehicule.BERLINE).size());
        assertTrue(vehiculeRepository.existsByIdVehiculeAndStatut(v1.getIdVehicule(), StatutVehicule.DISPONIBLE));
        assertFalse(vehiculeRepository.existsByIdVehiculeAndStatut(v1.getIdVehicule(), StatutVehicule.LOUE));
        assertTrue(vehiculeRepository.countByStatut(StatutVehicule.DISPONIBLE) >= 1);

        assertTrue(vehiculeRepository.findByTarifJournalierLessThan(new BigDecimal("100.00"))
                .stream().anyMatch(v -> v.getIdVehicule().equals(v2.getIdVehicule())));
        assertTrue(vehiculeRepository.findByTarifJournalierGreaterThan(new BigDecimal("150.00"))
                .stream().anyMatch(v -> v.getIdVehicule().equals(v1.getIdVehicule())));

        List<Vehicule> tries = vehiculeRepository.findAllByOrderByTarifJournalierAsc();
        assertTrue(tries.size() >= 2);
        for (int i = 1; i < tries.size(); i++) {
            if (tries.get(i - 1).getTarifJournalier() != null && tries.get(i).getTarifJournalier() != null) {
                assertTrue(tries.get(i - 1).getTarifJournalier().compareTo(tries.get(i).getTarifJournalier()) <= 0);
            }
        }
    }

    @Test
    @DisplayName("Partie I - Exercices 2 à 6 : Client, Reservation, Employe, Agence, Paiement")
    void testAutresRepositoriesQueryMethods() {
        // Exercice 2 : Client
        assertTrue(clientRepository.findByEmail(c1.getEmail()).isPresent());
        assertTrue(clientRepository.findByEmail("inexistant@nope.com").isEmpty());
        assertTrue(clientRepository.findByNumPermis(c1.getNumPermis()).isPresent());
        assertFalse(clientRepository.findByNomContaining("BenA8_").isEmpty());
        assertTrue(clientRepository.existsByEmail(c2.getEmail()));

        // Exercice 3 : Reservation
        assertEquals(2, reservationRepository.findByClientIdClient(c1.getIdClient()).size());
        assertFalse(reservationRepository.findByVehicule_IdVehiculeAndStatutNot(v1.getIdVehicule(), StatutReservation.ANNULEE).isEmpty());
        assertFalse(reservationRepository.findByStatut(StatutReservation.CONFIRMEE).isEmpty());
        assertFalse(reservationRepository.findByDateDebutBetween(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 20)).isEmpty());
        assertFalse(reservationRepository.findByDateFinAfter(LocalDate.of(2026, 12, 12)).isEmpty());
        assertFalse(reservationRepository.findByStatutAndVehiculeAgenceIdAgence(StatutReservation.CONFIRMEE, agenceTunis.getIdAgence()).isEmpty());
        assertTrue(reservationRepository.existsByVehicule_IdVehiculeAndStatut(v1.getIdVehicule(), StatutReservation.CONFIRMEE));

        // Exercice 4 : Employe
        assertEquals(1, employeRepository.findByAgenceNom(agenceTunis.getNom()).size());
        assertEquals(1, employeRepository.findByAgence_IdAgenceAndRole(agenceTunis.getIdAgence(), RoleEmploye.AGENT).size());
        assertFalse(employeRepository.findByNomContaining("EmployeA8").isEmpty());

        // Exercice 5 : Agence
        assertTrue(agenceRepository.findByVille("VilleTestA8_Tunis").isPresent());
        assertTrue(agenceRepository.findByNomContaining(agenceSousse.getNom()).isPresent());

        // Exercice 6 : Paiement
        assertEquals(1, paiementRepository.findByContrat_IdContrat(contrat1.getIdContrat()).size());
        assertFalse(paiementRepository.findByDatePaiementBetween(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1)).isEmpty());
    }

    @Test
    @DisplayName("Partie II - Exercices 7 à 10 : JPQL véhicules disponibles, à libérer, agrégations DTO et chevauchements")
    void testJpqlQueriesAndOverlaps() {
        // 7.1 : Période hors chevauchement (v1 réservé du 10 au 15 déc) -> disponible du 1 au 5 déc
        List<Vehicule> dispos = vehiculeRepository.rechercherVehiculesDisponibles(
                "VilleTestA8_Tunis", CategorieVehicule.BERLINE,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5));
        assertTrue(dispos.stream().anyMatch(v -> v.getIdVehicule().equals(v1.getIdVehicule())));

        // Chevauchement complet (12 au 14 déc) -> exclu
        List<Vehicule> chevauche = vehiculeRepository.rechercherVehiculesDisponibles(
                "VilleTestA8_Tunis", CategorieVehicule.BERLINE,
                LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 14));
        assertFalse(chevauche.stream().anyMatch(v -> v.getIdVehicule().equals(v1.getIdVehicule())));

        // Touche à la borne (15 au 18 déc) -> exclu
        List<Vehicule> borne = vehiculeRepository.rechercherVehiculesDisponibles(
                "VilleTestA8_Tunis", CategorieVehicule.BERLINE,
                LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 18));
        assertFalse(borne.stream().anyMatch(v -> v.getIdVehicule().equals(v1.getIdVehicule())));

        // 7.2 : Véhicules à libérer (v2 est LOUE avec dateFin = yesterday)
        List<Vehicule> aReleaser = vehiculeRepository.trouverVehiculesAReleaser(LocalDate.now());
        assertTrue(aReleaser.stream().anyMatch(v -> v.getIdVehicule().equals(v2.getIdVehicule())));

        // 8.1 : Top clients (c1 a 2 réservations)
        List<TopClientDTO> tops = reservationRepository.topClients(PageRequest.of(0, 5));
        assertFalse(tops.isEmpty());
        assertTrue(tops.stream().anyMatch(t -> t.clientId().equals(c1.getIdClient()) && t.nombreReservations() >= 2));

        // 9.1 : Chiffre d'affaires par agence
        List<ChiffreAffaireAgenceDTO> ca = contratRepository.chiffreAffaireParAgence();
        assertTrue(ca.stream().anyMatch(a -> a.agenceId().equals(agenceTunis.getIdAgence())
                && a.chiffreAffaires().compareTo(new BigDecimal("540.00")) >= 0));

        // 9.2 : Contrats à échéance proche
        List<Contrat> echeanceProche = contratRepository.trouverContratsAEcheanceProche(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 20));
        assertTrue(echeanceProche.stream().anyMatch(c -> c.getIdContrat().equals(contrat1.getIdContrat())));
    }

    @Test
    @DisplayName("Endpoints REST Atelier 8 via MockMvc")
    void testRestEndpointsAtelier8() throws Exception {
        mockMvc.perform(get("/vehicules/ville").param("ville", "VilleTestA8_Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(v1.getIdVehicule()));

        mockMvc.perform(get("/vehicules/recherche")
                        .param("ville", "VilleTestA8_Tunis")
                        .param("categorie", "BERLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categorie").value("BERLINE"));

        mockMvc.perform(get("/vehicules/statut")
                        .param("statut", "DISPONIBLE")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get("/vehicules/disponibles")
                        .param("ville", "VilleTestA8_Tunis")
                        .param("categorie", "BERLINE")
                        .param("dateDebut", "2026-12-01")
                        .param("dateFin", "2026-12-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(v1.getIdVehicule()));

        mockMvc.perform(get("/reservations/top-clients").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/reservations/chiffre-affaires-agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        // --- Nouveaux tests JPQL & Stats sur toutes les autres entités ---
        equipementRepository.save(Equipement.builder().libelle("GPS_A8_Test").build());
        maintenanceRepository.save(Maintenance.builder()
                .dateDebut(LocalDate.now().minusDays(1))
                .dateFin(LocalDate.now().plusDays(2))
                .description("Révision A8")
                .vehicule(v1)
                .build());

        mockMvc.perform(get("/agences/recherche").param("keyword", "VilleTestA8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/agences/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/clients/recherche").param("keyword", "BenA8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/clients/email").param("email", c1.getEmail()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(c1.getEmail()));

        mockMvc.perform(get("/employes/recherche").param("nom", "EmployeA8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/employes/stats/par-role"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/contrats/valides").param("valide", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/contrats/stats/chiffre-affaires-agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/paiements/contrat/" + contrat1.getIdContrat() + "/total"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/paiements/stats/par-mode"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/equipements/recherche").param("libelle", "GPS_A8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelle").value("GPS_A8_Test"));
        mockMvc.perform(get("/equipements/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/maintenances/en-cours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/maintenances/stats/par-vehicule"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/vehicules/stats/par-statut"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/vehicules/a-liberer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
