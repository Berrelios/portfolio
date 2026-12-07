package fr.ecole.gestion.repository;

import fr.ecole.gestion.model.Classe;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClasseRepository extends JpaRepository<Classe, Long> {

    Optional<Classe> findByCode(String code);
}
