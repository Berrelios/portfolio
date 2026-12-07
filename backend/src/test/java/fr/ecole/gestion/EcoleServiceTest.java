package fr.ecole.gestion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ecole.gestion.dto.EleveRequest;
import fr.ecole.gestion.exception.ResourceNotFoundException;
import fr.ecole.gestion.model.Sexe;
import fr.ecole.gestion.service.EcoleService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EcoleServiceTest {

    @Autowired
    private EcoleService ecoleService;

    @Test
    void creeLesCinqNiveauxEtDesEleves() {
        var classes = ecoleService.listerClasses();
        assertThat(classes).extracting(c -> c.code()).containsExactly("CP", "CE1", "CE2", "CM1", "CM2");
        assertThat(ecoleService.rechercherEleves(null, null)).isNotEmpty();
    }

    @Test
    void inscritPuisRetireUnEleve() {
        var cp = ecoleService.listerClasses().get(0);
        var cree = ecoleService.creerEleve(new EleveRequest(
                "Durand",
                "Nina",
                LocalDate.of(2020, 5, 2),
                Sexe.FEMININ,
                "4 avenue des Tilleuls",
                "69003",
                "Lyon",
                cp.id(),
                LocalDate.of(2026, 9, 1),
                "Marie Durand",
                "Mère",
                "06 00 11 22 33",
                "marie.durand@example.fr",
                null
        ));

        assertThat(ecoleService.rechercherEleves(cp.id(), "Nina"))
                .anyMatch(eleve -> eleve.id().equals(cree.id()));

        ecoleService.supprimerEleve(cree.id());

        assertThatThrownBy(() -> ecoleService.obtenirEleve(cree.id()))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
