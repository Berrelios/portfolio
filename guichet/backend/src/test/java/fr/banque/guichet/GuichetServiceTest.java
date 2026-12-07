package fr.banque.guichet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.banque.guichet.dto.Dtos.ClientRequest;
import fr.banque.guichet.dto.Dtos.CompteRequest;
import fr.banque.guichet.dto.Dtos.MouvementRequest;
import fr.banque.guichet.exception.RegleMetierException;
import fr.banque.guichet.model.TypeCompte;
import fr.banque.guichet.service.GuichetService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class GuichetServiceTest {

    @Autowired
    private GuichetService guichetService;

    @Test
    void refuseUnRetraitAuDelaDuSoldeEpargne() {
        long clientId = guichetService.creerClient(new ClientRequest(
                "Durand", "Nina", LocalDate.of(1990, 5, 2), null, "06 00 00 00 01", null, null
        )).id();
        long compteId = guichetService.ouvrirCompte(new CompteRequest(clientId, TypeCompte.EPARGNE, null)).id();
        guichetService.depot(new MouvementRequest(compteId, new BigDecimal("50.00"), null));

        assertThatThrownBy(() -> guichetService.retrait(new MouvementRequest(compteId, new BigDecimal("80.00"), null)))
                .isInstanceOf(RegleMetierException.class);

        assertThat(guichetService.comptes(clientId).get(0).solde()).isEqualByComparingTo("50.00");
    }

    @Test
    void autoriseLeDecouvertDuCompteCourant() {
        long clientId = guichetService.creerClient(new ClientRequest(
                "Colin", "Marc", LocalDate.of(1982, 2, 2), null, "06 00 00 00 02", null, null
        )).id();
        long compteId = guichetService.ouvrirCompte(new CompteRequest(clientId, TypeCompte.COURANT, null)).id();

        guichetService.retrait(new MouvementRequest(compteId, new BigDecimal("200.00"), null));

        assertThat(guichetService.comptes(clientId).get(0).solde()).isEqualByComparingTo("-200.00");
    }
}
