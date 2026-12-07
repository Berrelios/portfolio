package fr.banque.guichet.repository;

import fr.banque.guichet.model.Client;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @Query("""
            SELECT c FROM Client c
            WHERE :terme IS NULL
               OR LOWER(c.nom) LIKE LOWER(CONCAT('%', :terme, '%'))
               OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :terme, '%'))
            ORDER BY c.nom, c.prenom
            """)
    List<Client> rechercher(@Param("terme") String terme);
}
