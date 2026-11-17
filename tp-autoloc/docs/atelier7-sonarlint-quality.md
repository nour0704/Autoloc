# Atelier 7 — Rapport Qualité & Architecture

## 1. Affectation / Désaffectation (Partie 1)

### Principe
Spring Data JPA permet de modifier la clé étrangère d'une entité sans écrire de SQL.  
Il suffit de charger l'entité via le repository, de modifier le champ de relation, et de sauvegarder.

### Endpoints ajoutés

| Méthode | URL | Description |
|---------|-----|-------------|
| PUT | `/vehicules/{id}/affecter-agence/{agenceId}` | Affecter un véhicule à une agence |
| PUT | `/vehicules/{id}/desaffecter-agence` | Désaffecter un véhicule de son agence |
| PUT | `/employes/{id}/affecter-agence/{agenceId}` | Affecter un employé à une agence |
| PUT | `/employes/{id}/desaffecter-agence` | Désaffecter un employé de son agence |

### Extrait de code

```java
// VehiculeServiceImpl
@Transactional
public VehiculeDTO affecterVehiculeAAgence(Long vehiculeId, Long agenceId) {
    Vehicule v = vehiculeRepository.findById(vehiculeId)
        .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable", vehiculeId));
    Agence a = agenceRepository.findById(agenceId)
        .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable", agenceId));
    v.setAgence(a);
    return vehiculeMapper.toDto(vehiculeRepository.save(v));
}
```

---

## 2. DTOs & MapStruct (Partie 2)

### Pourquoi des DTOs ?

| Problème sans DTO | Solution avec DTO |
|---|---|
| L'entité JPA expose les relations lazy → risque de `LazyInitializationException` | Le DTO ne contient que les champs nécessaires |
| Modification du schéma DB = modification de l'API REST | DTO découple domaine et API |
| Sérialisation JSON des entités peut créer des boucles infinies | DTO casse les cycles |
| Données sensibles exposées (ex : mot de passe) | DTO ne contient que ce qu'on veut exposer |

### DTOs créés

```
web/dto/
  AgenceDTO.java          → id, nom, ville, adresse, telephone
  ClientDTO.java          → id, nom, prenom, email, telephone, numPermis, dateInscription
  ContratDTO.java         → id, dateSignature, montantTotal, valide, reservationId
  EmployeDTO.java         → id, nom, prenom, role, agenceId
  EquipementDTO.java      → id, nom, description
  MaintenanceDTO.java     → id, dateDebut, dateFin, description, cout, vehiculeId
  PaiementDTO.java        → id, montant, datePaiement, modePaiement, contratId
  ReservationRequestDTO.java  → clientId, vehiculeId, dateDebut, dateFin
  ReservationResponseDTO.java → id, clientId, vehiculeId, dateDebut, dateFin, statut, montantTotal
  VehiculeDTO.java        → id, immatriculation, marque, modele, categorie, tarifJournalier, statut, agenceId
```

### MapStruct

MapStruct génère automatiquement le code de mapping entre entité et DTO à la compilation.

```java
@Mapper(componentModel = "spring")
public interface VehiculeMapper {
    @Mapping(target = "id", source = "idVehicule")
    @Mapping(target = "agenceId", source = "agence.idAgence")
    VehiculeDTO toDto(Vehicule vehicule);

    @Mapping(target = "idVehicule", source = "id")
    @Mapping(target = "agence", ignore = true)
    Vehicule toEntity(VehiculeDTO dto);
}
```

**Configuration pom.xml :**
```xml
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>1.5.5.Final</version>
</dependency>
<!-- Dans annotationProcessorPaths : mapstruct-processor + lombok-mapstruct-binding -->
```

---

## 3. Adaptation Services & Contrôleurs (Partie 3)

### Règles appliquées
- Toutes les interfaces de service retournent des DTOs (jamais des entités JPA)
- Les contrôleurs reçoivent et retournent des DTOs via `ResponseEntity<...DTO>`
- Le mapping entité ↔ DTO est fait **dans la couche service**, pas dans le contrôleur

### Flux de données

```
Client HTTP
    ↓  JSON
Controller (@RestController)
    ↓  DTO
Service (IXxxService)
    ↓  Entity ← MapStruct
Repository (JPA)
    ↓
Base de données MySQL
```

---

## 4. Qualité de code — SonarLint (Partie 4)

### Anomalies détectées et corrigées

| # | Fichier | Problème SonarLint | Correction |
|---|---------|-------------------|------------|
| 1 | `ResourceNotFoundException.java` | Constructeur manquant pour message simple | Ajout d'un constructeur `(String message)` |
| 2 | Plusieurs mappers | Propriété non mappée (`idAgence` vs `id`) | Ajout d'annotations `@Mapping` explicites |
| 3 | `ContratController`, `ClientController`, etc. | `@RequestBody` sans `@Valid` → validation Bean ignorée | Ajout de `@Valid` sur chaque paramètre |
| 4 | `Contrat.java` | `@Builder` ignore l'expression d'initialisation de `paiements = new ArrayList<>()` | Annotée `@Builder.Default` |
| 5 | `PaiementController` | Contrôleur en lecture seule alors que les paiements doivent être créables | Ajout de `POST /paiements` avec `creer()` |
| 6 | `TpAutolocApplicationTests` | Tests utilisant les entités au lieu des DTOs après refactoring | Mis à jour pour utiliser les DTOs |

### Bonnes pratiques maintenues
- `@Transactional(readOnly = true)` sur toutes les méthodes de lecture
- `@Transactional` uniquement sur les méthodes d'écriture
- Pas de `System.out.println` dans le code de production (logs via SLF4J)
- Exceptions métier centralisées dans `GlobalExceptionHandler`

---

## 5. Validation (Partie 5)

### Bean Validation (@Valid + annotations Jakarta)

| DTO | Champ | Contrainte |
|-----|-------|-----------|
| `AgenceDTO` | `nom` | `@NotBlank` |
| `ClientDTO` | `nom`, `prenom` | `@NotBlank` |
| `ClientDTO` | `email` | `@NotBlank` + `@Email` |
| `VehiculeDTO` | `immatriculation`, `marque`, `modele` | `@NotBlank` |
| `VehiculeDTO` | `categorie`, `tarifJournalier` | `@NotNull` |
| `VehiculeDTO` | `tarifJournalier` | `@Positive` |
| `PaiementDTO` | `montant` | `@NotNull` + `@Positive` |
| `PaiementDTO` | `modePaiement` | `@NotNull` |
| `ContratDTO` | `montantTotal` | `@PositiveOrZero` |
| `ReservationRequestDTO` | `clientId`, `vehiculeId`, `dateDebut`, `dateFin` | `@NotNull` |

### GlobalExceptionHandler

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    List<String> errors = ex.getBindingResult().getFieldErrors()
        .stream()
        .map(e -> e.getField() + " : " + e.getDefaultMessage())
        .toList();
    return ResponseEntity.badRequest()
        .body(new ErrorResponse(400, "Validation échouée", errors));
}
```

### Validateur personnalisé — ReservationRequestValidator

Implémente `org.springframework.validation.Validator` pour vérifier :
1. `dateDebut` ≥ aujourd'hui (pas dans le passé)
2. `dateFin` > `dateDebut` (au moins 1 jour)

```java
@Component
public class ReservationRequestValidator implements Validator {
    @Override
    public void validate(Object target, Errors errors) {
        ReservationRequestDTO dto = (ReservationRequestDTO) target;
        LocalDate today = LocalDate.now();
        if (dto.getDateDebut() != null && dto.getDateDebut().isBefore(today)) {
            errors.rejectValue("dateDebut", "dateDebut.passe",
                "La date de début ne peut pas être dans le passé");
        }
        if (dto.getDateDebut() != null && dto.getDateFin() != null
                && !dto.getDateFin().isAfter(dto.getDateDebut())) {
            errors.rejectValue("dateFin", "dateFin.invalide",
                "La date de fin doit être postérieure à la date de début");
        }
    }
}
```

---

## 6. Tests — Récapitulatif

| Classe de test | Tests | Statut |
|---|---|---|
| `TpAutolocApplicationTests` | 12 | ✅ |
| `ReservationServiceTest` | 5 | ✅ |
| `ContratControllerTest` | 6 | ✅ |
| `AffectationTest` | 5 | ✅ |
| `ValidationTest` | 6 | ✅ |
| **TOTAL** | **34** | **✅ BUILD SUCCESS** |
