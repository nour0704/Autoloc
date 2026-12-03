package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Client;

import java.util.List;
import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {

    // --- Partie I : Exercice 2 (Query Methods) ---
    Optional<Client> findByEmail(String email);

    Optional<Client> findByNumPermis(String numPermis);

    List<Client> findByNomContaining(String nom);

    boolean existsByEmail(String email);

    // --- Partie II : JPQL ---
    @Query("""
            SELECT c FROM Client c
            WHERE LOWER(c.nom) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Client> rechercherClients(@Param("keyword") String keyword);
}
