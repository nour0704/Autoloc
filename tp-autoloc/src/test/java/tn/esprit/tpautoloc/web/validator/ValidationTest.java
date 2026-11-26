package tn.esprit.tpautoloc.web.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import tn.esprit.tpautoloc.exception.GlobalExceptionHandler;
import tn.esprit.tpautoloc.web.controller.*;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ValidationTest {

    @Autowired
    private AgenceController agenceController;

    @Autowired
    private ContratController contratController;

    @Autowired
    private ClientController clientController;

    @Autowired
    private VehiculeController vehiculeController;

    @Autowired
    private PaiementController paiementController;

    @Autowired
    private ReservationController reservationController;

    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @Autowired
    private ReservationRequestValidator reservationRequestValidator;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(agenceController, contratController, clientController, vehiculeController, paiementController, reservationController)
                .setControllerAdvice(globalExceptionHandler)
                .build();
    }

    @Test
    @DisplayName("5.6: Créer un client avec un email invalide -> rejeté (400)")
    void testClientEmailInvalide() throws Exception {
        String json = """
            {
                "nom": "Dupont",
                "prenom": "Jean",
                "email": "email-invalide-sans-arobase"
            }
            """;

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("5.6: Créer un véhicule sans immatriculation -> rejeté (400)")
    void testVehiculeSansImmatriculation() throws Exception {
        String json = """
            {
                "marque": "Peugeot",
                "modele": "208",
                "categorie": "CITADINE",
                "tarifJournalier": 100.00,
                "agenceId": 1
            }
            """;

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("5.6: Créer un paiement avec montant nul ou négatif -> rejeté (400)")
    void testPaiementMontantNegatifOuNul() throws Exception {
        String jsonNegatif = """
            {
                "montant": -50.00,
                "modePaiement": "CARTE",
                "contratId": 1
            }
            """;

        mockMvc.perform(post("/paiements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonNegatif))
                .andExpect(status().isBadRequest());

        String jsonNul = """
            {
                "montant": 0.00,
                "modePaiement": "CARTE",
                "contratId": 1
            }
            """;

        mockMvc.perform(post("/paiements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonNul))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("5.6: Envoyer une réservation sans date début ou fin -> rejeté (400)")
    void testReservationDatesNulles() throws Exception {
        String jsonSansDates = """
            {
                "clientId": 1,
                "vehiculeId": 1
            }
            """;

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonSansDates))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("5.6: Validateur personnalisé - dateFin antérieure ou égale à dateDebut")
    void testReservationRequestValidatorDatesIncoherentes() {
        // Date fin antérieure à date début
        ReservationRequestDTO dtoAnterieure = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(LocalDate.now().plusDays(5))
                .dateFin(LocalDate.now().plusDays(2))
                .build();

        Errors errors = new BeanPropertyBindingResult(dtoAnterieure, "reservationRequestDTO");
        reservationRequestValidator.validate(dtoAnterieure, errors);
        assertTrue(errors.hasFieldErrors("dateFin"));

        // Date fin égale à date début
        ReservationRequestDTO dtoEgales = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(LocalDate.now().plusDays(3))
                .dateFin(LocalDate.now().plusDays(3))
                .build();

        Errors errorsEgales = new BeanPropertyBindingResult(dtoEgales, "reservationRequestDTO");
        reservationRequestValidator.validate(dtoEgales, errorsEgales);
        assertTrue(errorsEgales.hasFieldErrors("dateFin"));

        // Date début passée
        ReservationRequestDTO dtoPassee = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(LocalDate.now().minusDays(1))
                .dateFin(LocalDate.now().plusDays(3))
                .build();

        Errors errorsPassee = new BeanPropertyBindingResult(dtoPassee, "reservationRequestDTO");
        reservationRequestValidator.validate(dtoPassee, errorsPassee);
        assertTrue(errorsPassee.hasFieldErrors("dateDebut"));
    }

    @Test
    @DisplayName("5.6: Validateur personnalisé - dates cohérentes -> validation réussie")
    void testReservationRequestValidatorDatesCoherentes() {
        ReservationRequestDTO dtoValide = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(LocalDate.now().plusDays(1))
                .dateFin(LocalDate.now().plusDays(5))
                .build();

        Errors errors = new BeanPropertyBindingResult(dtoValide, "reservationRequestDTO");
        reservationRequestValidator.validate(dtoValide, errors);
        assertFalse(errors.hasErrors());
    }

    @Test
    @DisplayName("5.6: Créer une agence avec nom vide -> rejeté (400)")
    void testAgenceNomVide() throws Exception {
        String json = """
            {
                "nom": "",
                "ville": "Tunis"
            }
            """;

        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("5.6: Créer un contrat avec montant négatif -> rejeté (400)")
    void testContratMontantNegatif() throws Exception {
        String json = """
            {
                "dateSignature": "2026-12-01",
                "montantTotal": -100.00,
                "valide": true
            }
            """;

        mockMvc.perform(post("/contrats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
