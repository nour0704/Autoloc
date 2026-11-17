package tn.esprit.tpautoloc;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.tpautoloc.domain.*;
import tn.esprit.tpautoloc.domain.enums.*;
import tn.esprit.tpautoloc.repository.*;
import tn.esprit.tpautoloc.service.*;
import tn.esprit.tpautoloc.web.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@SpringBootTest
class TpAutolocApplicationTests {

    // ========================================================
    // INJECTION DES SERVICES (ATELIER 4 / ATELIER 7 DTO)
    // ========================================================
    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private IClientService clientService;

    @Autowired
    private IVehiculeService vehiculeService;

    @Autowired
    private IEmployeService employeService;

    @Autowired
    private IEquipementService equipementService;

    @Autowired
    private IContratService contratService;

    @Autowired
    private IMaintenanceService maintenanceService;

    @Autowired
    private IReservationService reservationService;

    @Autowired
    private IPaiementService paiementService;

    // ========================================================
    // INJECTION DES REPOSITORIES (ATELIER 3)
    // ========================================================
    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IEmployeRepository employeRepository;

    @Autowired
    private IContratRepository contratRepository;

    @Autowired
    private IPaiementRepository paiementRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IMaintenanceRepository maintenanceRepository;

    @Autowired
    private IEquipementRepository equipementRepository;

    // ========================================================
    // ATELIER 4 / 7 : TEST GUIDE DE AGENCE SERVICE (DTO)
    // ========================================================
    @Test
    void testAgenceService() {
        System.out.println("========== TEST AGENCE SERVICE ==========");

        // 1. Créer une instance d'AgenceDTO
        AgenceDTO agence = AgenceDTO.builder()
                .nom("AutoLoc Ennasr")
                .ville("Ariana")
                .adresse("Avenue Hedi Nouira")
                .telephone("70123456")
                .build();

        // 2. Enregistrer l'agence avec create()
        AgenceDTO savedAgence = agenceService.create(agence);
        assertNotNull(savedAgence, "L'agence créée ne doit pas être null");
        assertNotNull(savedAgence.getId(), "L'id de l'agence doit être généré");

        // 3. Afficher l'objet retourné
        System.out.println("[create] Agence créée : " + savedAgence);

        // 4. Afficher toutes les agences avec findAll()
        List<AgenceDTO> agences = agenceService.findAll();
        assertNotNull(agences);
        assertFalse(agences.isEmpty(), "La liste des agences ne doit pas être vide");
        System.out.println("[findAll] Liste des agences : " + agences);

        // 5. Récupérer une agence avec findById() et afficher le résultat
        AgenceDTO foundAgence = agenceService.findById(savedAgence.getId());
        assertNotNull(foundAgence);
        assertEquals("AutoLoc Ennasr", foundAgence.getNom());
        System.out.println("[findById] Agence trouvée : " + foundAgence);

        // Test update()
        savedAgence.setAdresse("Avenue Hedi Nouira Résidence Les Pins");
        AgenceDTO updatedAgence = agenceService.update(savedAgence.getId(), savedAgence);
        assertEquals("Avenue Hedi Nouira Résidence Les Pins", updatedAgence.getAdresse());
        System.out.println("[update] Agence modifiée : " + updatedAgence);

        // 6. Afficher le nombre d'agences avec count()
        long count = agenceService.count();
        assertTrue(count > 0);
        System.out.println("[count] Nombre total d'agences : " + count);

        // 7. Supprimer l'agence avec deleteById(), puis vérifier qu'elle n'existe plus
        Long idToDelete = savedAgence.getId();
        agenceService.deleteById(idToDelete);
        boolean existsAfterDelete = agenceService.existsById(idToDelete);
        assertFalse(existsAfterDelete, "L'agence ne doit plus exister après deleteById()");
        System.out.println("[deleteById] Agence supprimée. Existe encore ? " + existsAfterDelete);
        System.out.println("================================================================\n");
    }

    // ========================================================
    // ATELIER 4 / 7 : TEST GUIDE DE CLIENT SERVICE (DTO)
    // ========================================================
    @Test
    void testClientService() {
        System.out.println("========== TEST CLIENT SERVICE ==========");

        // 1. Créer deux clients en utilisant ClientDTO
        ClientDTO client1 = ClientDTO.builder()
                .nom("Ayari")
                .prenom("Yassine")
                .email("yassine.ayari@esprit.tn")
                .telephone("50112233")
                .numPermis("PERMIS-001")
                .dateInscription(LocalDate.now())
                .build();

        ClientDTO client2 = ClientDTO.builder()
                .nom("Kacem")
                .prenom("Nour")
                .email("nour.kacem@esprit.tn")
                .telephone("55443322")
                .numPermis("PERMIS-002")
                .dateInscription(LocalDate.now())
                .build();

        // 2. Enregistrer les deux clients
        ClientDTO saved1 = clientService.create(client1);
        ClientDTO saved2 = clientService.create(client2);
        assertNotNull(saved1);
        assertNotNull(saved1.getId());
        assertNotNull(saved2);
        assertNotNull(saved2.getId());
        System.out.println("[create] Client 1 créé : " + saved1);
        System.out.println("[create] Client 2 créé : " + saved2);

        // 3. Afficher la liste avec findAll()
        List<ClientDTO> clients = clientService.findAll();
        assertNotNull(clients);
        assertTrue(clients.size() >= 2);
        System.out.println("[findAll] Liste des clients : " + clients);

        // 4. Rechercher un client avec findById()
        ClientDTO foundClient = clientService.findById(saved1.getId());
        assertNotNull(foundClient);
        assertEquals("Ayari", foundClient.getNom());
        System.out.println("[findById] Client trouvé : " + foundClient);

        // Test update()
        saved1.setTelephone("50999888");
        ClientDTO updatedClient = clientService.update(saved1.getId(), saved1);
        assertEquals("50999888", updatedClient.getTelephone());
        System.out.println("[update] Client modifié : " + updatedClient);

        // 5. Afficher le nombre de clients avec count()
        long count = clientService.count();
        assertTrue(count >= 2);
        System.out.println("[count] Nombre total de clients : " + count);

        // 6. Supprimer le client avec deleteById(), puis vérifier qu'il n'existe plus
        Long idToDelete = saved2.getId();
        clientService.deleteById(idToDelete);
        boolean existsAfterDelete = clientService.existsById(idToDelete);
        assertFalse(existsAfterDelete);
        System.out.println("[deleteById] Client supprimé. Existe encore ? " + existsAfterDelete);
        System.out.println("================================================================\n");
    }

    // ========================================================
    // ATELIER 4 / 7 : TEST GUIDE DE VEHICULE SERVICE (DTO)
    // ========================================================
    @Test
    void testVehiculeService() {
        System.out.println("========== TEST VEHICULE SERVICE ==========");

        // 1. Créer un véhicule avec VehiculeDTO
        VehiculeDTO vehicule = VehiculeDTO.builder()
                .immatriculation("240-TN-1122")
                .marque("Volkswagen")
                .modele("Golf 8")
                .categorie(CategorieVehicule.BERLINE)
                .tarifJournalier(new BigDecimal("150.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .build();

        // 2. Enregistrer le véhicule
        VehiculeDTO savedVehicule = vehiculeService.create(vehicule);
        assertNotNull(savedVehicule);
        assertNotNull(savedVehicule.getId());
        System.out.println("[create] Véhicule créé : " + savedVehicule);

        // 3. Afficher tous les véhicules avec findAll()
        List<VehiculeDTO> vehicules = vehiculeService.findAll();
        assertNotNull(vehicules);
        assertFalse(vehicules.isEmpty());
        System.out.println("[findAll] Liste des véhicules : " + vehicules);

        // 4. Rechercher une voiture avec findById()
        VehiculeDTO foundVehicule = vehiculeService.findById(savedVehicule.getId());
        assertNotNull(foundVehicule);
        assertEquals("Volkswagen", foundVehicule.getMarque());
        System.out.println("[findById] Véhicule trouvé : " + foundVehicule);

        // Test update()
        savedVehicule.setTarifJournalier(new BigDecimal("165.00"));
        savedVehicule.setStatut(StatutVehicule.LOUE);
        VehiculeDTO updatedVehicule = vehiculeService.update(savedVehicule.getId(), savedVehicule);
        assertEquals(new BigDecimal("165.00"), updatedVehicule.getTarifJournalier());
        assertEquals(StatutVehicule.LOUE, updatedVehicule.getStatut());
        System.out.println("[update] Véhicule modifié : " + updatedVehicule);

        // 5. Afficher le nombre de véhicules avec count()
        long count = vehiculeService.count();
        assertTrue(count > 0);
        System.out.println("[count] Nombre total de véhicules : " + count);

        // 6. Supprimer le véhicule avec deleteById()
        Long idToDelete = savedVehicule.getId();
        vehiculeService.deleteById(idToDelete);
        boolean existsAfterDelete = vehiculeService.existsById(idToDelete);
        assertFalse(existsAfterDelete);
        System.out.println("[deleteById] Véhicule supprimé. Existe encore ? " + existsAfterDelete);
        System.out.println("==================================================================\n");
    }

    // ========================================================
    // ATELIER 4 / 7 : EXERCICES AUTONOMES (DTO)
    // ========================================================

    @Test
    void testEmployeService() {
        System.out.println("========== TEST EMPLOYE SERVICE ==========");

        // 1. Création avec create()
        EmployeDTO employe = EmployeDTO.builder()
                .nom("Mejri")
                .prenom("Hassen")
                .role(RoleEmploye.MANAGER)
                .build();

        EmployeDTO savedEmploye = employeService.create(employe);
        assertNotNull(savedEmploye);
        assertNotNull(savedEmploye.getId());
        System.out.println("[create] Employé créé : " + savedEmploye);

        // 2. Lecture avec findById() et findAll()
        EmployeDTO found = employeService.findById(savedEmploye.getId());
        assertNotNull(found);
        System.out.println("[findById] Employé trouvé : " + found);

        List<EmployeDTO> employes = employeService.findAll();
        assertFalse(employes.isEmpty());
        System.out.println("[findAll] Liste des employés : " + employes);

        // 3. Vérification avec existsById()
        boolean exists = employeService.existsById(savedEmploye.getId());
        assertTrue(exists);
        System.out.println("[existsById] Existe : " + exists);

        // 4. Suppression avec deleteById()
        employeService.deleteById(savedEmploye.getId());
        boolean existsAfterDelete = employeService.existsById(savedEmploye.getId());
        assertFalse(existsAfterDelete);
        System.out.println("[deleteById] Employé supprimé. Existe encore ? " + existsAfterDelete);
        System.out.println("=================================================================\n");
    }

    @Test
    void testEquipementService() {
        System.out.println("========== TEST EQUIPEMENT SERVICE ==========");

        // 1. Création avec create()
        EquipementDTO equipement = EquipementDTO.builder()
                .libelle("Siège Bébé Confort")
                .build();

        EquipementDTO savedEquipement = equipementService.create(equipement);
        assertNotNull(savedEquipement);
        assertNotNull(savedEquipement.getId());
        System.out.println("[create] Equipement créé : " + savedEquipement);

        // 2. Lecture avec findById() et findAll()
        EquipementDTO found = equipementService.findById(savedEquipement.getId());
        assertNotNull(found);
        System.out.println("[findById] Equipement trouvé : " + found);

        List<EquipementDTO> equipements = equipementService.findAll();
        assertFalse(equipements.isEmpty());
        System.out.println("[findAll] Liste des équipements : " + equipements);

        // 3. Vérification avec existsById()
        boolean exists = equipementService.existsById(savedEquipement.getId());
        assertTrue(exists);
        System.out.println("[existsById] Existe : " + exists);

        // 4. Suppression avec deleteById()
        equipementService.deleteById(savedEquipement.getId());
        boolean existsAfterDelete = equipementService.existsById(savedEquipement.getId());
        assertFalse(existsAfterDelete);
        System.out.println("[deleteById] Equipement supprimé. Existe encore ? " + existsAfterDelete);
        System.out.println("====================================================================\n");
    }

    @Test
    void testContratService() {
        System.out.println("========== TEST CONTRAT SERVICE ==========");

        // 1. Création avec create()
        ContratDTO contrat = ContratDTO.builder()
                .dateSignature(LocalDate.now())
                .montantTotal(new BigDecimal("680.00"))
                .valide(true)
                .build();

        ContratDTO savedContrat = contratService.create(contrat);
        assertNotNull(savedContrat);
        assertNotNull(savedContrat.getId());
        System.out.println("[create] Contrat créé : " + savedContrat);

        // 2. Lecture avec findById() et findAll()
        ContratDTO found = contratService.findById(savedContrat.getId());
        assertNotNull(found);
        System.out.println("[findById] Contrat trouvé : " + found);

        List<ContratDTO> contrats = contratService.findAll();
        assertFalse(contrats.isEmpty());
        System.out.println("[findAll] Liste des contrats : " + contrats);

        // 3. Vérification avec existsById()
        boolean exists = contratService.existsById(savedContrat.getId());
        assertTrue(exists);
        System.out.println("[existsById] Existe : " + exists);

        // 4. Suppression avec deleteById()
        contratService.deleteById(savedContrat.getId());
        boolean existsAfterDelete = contratService.existsById(savedContrat.getId());
        assertFalse(existsAfterDelete);
        System.out.println("[deleteById] Contrat supprimé. Existe encore ? " + existsAfterDelete);
        System.out.println("=================================================================\n");
    }

    @Test
    void testMaintenanceService() {
        System.out.println("========== TEST MAINTENANCE SERVICE ==========");
        MaintenanceDTO maintenance = MaintenanceDTO.builder()
                .dateDebut(LocalDate.now())
                .dateFin(LocalDate.now().plusDays(3))
                .description("Révision freinage et disques")
                .build();

        MaintenanceDTO saved = maintenanceService.create(maintenance);
        assertNotNull(saved);
        assertNotNull(saved.getId());
        System.out.println("[create] Maintenance créée : " + saved);

        MaintenanceDTO found = maintenanceService.findById(saved.getId());
        assertNotNull(found);
        System.out.println("[findById] Maintenance trouvée : " + found);

        maintenanceService.deleteById(saved.getId());
        assertFalse(maintenanceService.existsById(saved.getId()));
        System.out.println("[deleteById] Maintenance supprimée.");
        System.out.println("==============================================\n");
    }

    @Test
    void testReservationService() {
        System.out.println("========== TEST RESERVATION SERVICE ==========");
        ReservationRequestDTO reservation = ReservationRequestDTO.builder()
                .dateDebut(LocalDate.now())
                .dateFin(LocalDate.now().plusDays(4))
                .build();

        ReservationResponseDTO saved = reservationService.create(reservation);
        assertNotNull(saved);
        assertNotNull(saved.getId());
        System.out.println("[create] Réservation créée : " + saved);

        ReservationResponseDTO found = reservationService.findById(saved.getId());
        assertNotNull(found);
        System.out.println("[findById] Réservation trouvée : " + found);

        reservationService.deleteById(saved.getId());
        assertFalse(reservationService.existsById(saved.getId()));
        System.out.println("[deleteById] Réservation supprimée.");
        System.out.println("==============================================\n");
    }

    @Test
    void testPaiementService() {
        System.out.println("========== TEST PAIEMENT SERVICE ==========");
        long count = paiementService.count();
        System.out.println("[count] Nombre de paiements : " + count);

        List<PaiementDTO> list = paiementService.findAll();
        assertNotNull(list);
        System.out.println("[findAll] Paiements existants : " + list.size());
        System.out.println("===========================================\n");
    }

    // ========================================================
    // ATELIER 3 : TESTS DES REPOSITORIES
    // ========================================================
    @Test
    void testAgenceRepository() {
        Agence agence = new Agence();
        agence.setNom("Agence Rep Test");
        agence.setAdresse("Adresse Rep");
        Agence saved = agenceRepository.save(agence);
        assertNotNull(saved.getIdAgence());

        assertTrue(agenceRepository.findById(saved.getIdAgence()).isPresent());
        agenceRepository.deleteById(saved.getIdAgence());
        assertFalse(agenceRepository.existsById(saved.getIdAgence()));
    }

    @Test
    void testClientRepository() {
        Client c = new Client();
        c.setNom("Test Client Rep");
        c.setEmail("rep@esprit.tn");
        Client saved = clientRepository.save(c);
        assertNotNull(saved.getIdClient());
        assertTrue(clientRepository.existsById(saved.getIdClient()));
    }

    @Test
    void testVehiculeRepository() {
        Vehicule v = new Vehicule();
        v.setImmatriculation("REP-001");
        v.setTarifJournalier(new BigDecimal("100.00"));
        Vehicule saved = vehiculeRepository.save(v);
        assertNotNull(saved.getIdVehicule());
        vehiculeRepository.deleteById(saved.getIdVehicule());
        assertFalse(vehiculeRepository.existsById(saved.getIdVehicule()));
    }
}
