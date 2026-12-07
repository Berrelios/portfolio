package fr.banque.guichet.repository;

import fr.banque.guichet.model.Compte;
import fr.banque.guichet.model.TypeCompte;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CompteRepository extends JpaRepository<Compte, Long> {

    @Query("""
            SELECT c FROM Compte c
            JOIN FETCH c.client
            ORDER BY c.client.nom, c.client.prenom, c.numero
            """)
    List<Compte> findAllWithClient();

    @Query("""
            SELECT c FROM Compte c
            JOIN FETCH c.client
            WHERE c.client.id = :clientId
            ORDER BY c.numero
            """)
    List<Compte> findByClientId(Long clientId);

    List<Compte> findByType(TypeCompte type);
}
