package fr.ecole.gestion.repository;

import fr.ecole.gestion.model.Eleve;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EleveRepository extends JpaRepository<Eleve, Long> {

    long countByClasseId(Long classeId);

    @Query("""
            SELECT e FROM Eleve e
            JOIN FETCH e.classe c
            WHERE (:classeId IS NULL OR c.id = :classeId)
              AND (
                    :terme IS NULL
                    OR LOWER(e.nom) LIKE LOWER(CONCAT('%', :terme, '%'))
                    OR LOWER(e.prenom) LIKE LOWER(CONCAT('%', :terme, '%'))
                    OR LOWER(e.nomResponsable) LIKE LOWER(CONCAT('%', :terme, '%'))
                  )
            ORDER BY c.ordre, e.nom, e.prenom
            """)
    List<Eleve> rechercher(@Param("classeId") Long classeId, @Param("terme") String terme);

    @Query("""
            SELECT e FROM Eleve e
            JOIN FETCH e.classe
            WHERE e.id = :id
            """)
    java.util.Optional<Eleve> findWithClasseById(@Param("id") Long id);
}
