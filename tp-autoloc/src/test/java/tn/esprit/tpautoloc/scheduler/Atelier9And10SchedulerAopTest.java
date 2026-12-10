package tn.esprit.tpautoloc.scheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.config.AgenceGlobalConfig;
import tn.esprit.tpautoloc.domain.Client;
import tn.esprit.tpautoloc.domain.Contrat;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.repository.IClientRepository;
import tn.esprit.tpautoloc.repository.IContratRepository;
import tn.esprit.tpautoloc.repository.IReservationRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.service.IAgenceService;
import tn.esprit.tpautoloc.service.IVehiculeService;
import tn.esprit.tpautoloc.web.controller.SchedulerTestController;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class Atelier9And10SchedulerAopTest {

    @Autowired
    private SchedulerTestController schedulerTestController;

    @Autowired
    private ContratEcheanceScheduler contratEcheanceScheduler;

    @Autowired
    private VehiculeReleaseScheduler vehiculeReleaseScheduler;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IContratRepository contratRepository;

    @Autowired
    private IVehiculeService vehiculeService;

    @Autowired
    private IAgenceService agenceService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(schedulerTestController).build();
    }

    @Test
    @DisplayName("Atelier 9 - Singleton AgenceGlobalConfig")
    void testAgenceGlobalConfigSingleton() {
        AgenceGlobalConfig c1 = AgenceGlobalConfig.getInstance();
        AgenceGlobalConfig c2 = AgenceGlobalConfig.getInstance();
        assertSame(c1, c2);
        assertEquals(0, new BigDecimal("25.00").compareTo(c1.getTarifPenaliteRetardParJour()));
        assertEquals(48, c1.getSeuilAlerteEcheanceHeures());
    }

    @Test
    @DisplayName("Atelier 9 - Détection échéances contrats et libération véhicules")
    void testSchedulersEtEndpoints() throws Exception {
        Client client = clientRepository.save(Client.builder()
                .nom("SchedulerTest")
                .prenom("User")
                .email("sched." + System.nanoTime() + "@test.com")
                .build());

        Vehicule vehiculeExpire = vehiculeRepository.save(Vehicule.builder()
                .immatriculation("SCH-1-" + System.nanoTime())
                .marque("Renault")
                .modele("Clio")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("80.00"))
                .statut(StatutVehicule.LOUE)
                .build());

        Reservation resExpiree = reservationRepository.save(Reservation.builder()
                .client(client)
                .vehicule(vehiculeExpire)
                .dateDebut(LocalDate.now().minusDays(5))
                .dateFin(LocalDate.now().minusDays(1))
                .statut(StatutReservation.CONFIRMEE)
                .build());

        Contrat contratProche = contratRepository.save(Contrat.builder()
                .dateSignature(LocalDate.now().minusDays(3))
                .montantTotal(new BigDecimal("300.00"))
                .valide(true)
                .build());

        reservationRepository.save(Reservation.builder()
                .client(client)
                .vehicule(vehiculeExpire)
                .contrat(contratProche)
                .dateDebut(LocalDate.now())
                .dateFin(LocalDate.now().plusDays(1))
                .statut(StatutReservation.ANNULEE)
                .build());

        mockMvc.perform(post("/test/scheduler/contrats-echeance"))
                .andExpect(status().isOk())
                .andExpect(content().string("Traitement execute. Verifier les logs."));

        mockMvc.perform(post("/test/scheduler/liberation-vehicules"))
                .andExpect(status().isOk())
                .andExpect(content().string("Traitement execute. Verifier les logs."));

        Vehicule apres = vehiculeRepository.findById(vehiculeExpire.getIdVehicule()).orElseThrow();
        Reservation resApres = reservationRepository.findById(resExpiree.getIdReservation()).orElseThrow();
        assertEquals(StatutVehicule.DISPONIBLE, apres.getStatut());
        assertEquals(StatutReservation.TERMINEE, resApres.getStatut());
    }

    @Test
    @DisplayName("Atelier 10 - Aspects Spring AOP (Logging, Performance, Exception)")
    void testSpringAopAspects() {
        assertTrue(vehiculeService.count() >= 0);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                agenceService.testerExceptionAOP());
        assertEquals("Exception volontaire pour tester ExceptionHandlingAspect", ex.getMessage());
    }
}
