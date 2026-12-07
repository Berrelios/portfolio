package fr.banque.guichet.repository;

import fr.banque.guichet.model.Operation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OperationRepository extends JpaRepository<Operation, Long> {

    @Query("""
            SELECT o FROM Operation o
            JOIN FETCH o.compte c
            JOIN FETCH c.client
            WHERE c.id = :compteId
            ORDER BY o.dateOperation DESC, o.id DESC
            """)
    List<Operation> findByCompteId(Long compteId);

    @Query("""
            SELECT o FROM Operation o
            JOIN FETCH o.compte c
            JOIN FETCH c.client
            ORDER BY o.dateOperation DESC, o.id DESC
            """)
    List<Operation> findRecent();
}
