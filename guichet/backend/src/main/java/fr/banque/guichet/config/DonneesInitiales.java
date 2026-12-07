package fr.banque.guichet.config;

import fr.banque.guichet.dto.Dtos.ClientRequest;
import fr.banque.guichet.dto.Dtos.CompteRequest;
import fr.banque.guichet.dto.Dtos.MouvementRequest;
import fr.banque.guichet.dto.Dtos.VirementRequest;
import fr.banque.guichet.model.TypeCompte;
import fr.banque.guichet.repository.ClientRepository;
import fr.banque.guichet.service.GuichetService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DonneesInitiales implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final GuichetService guichetService;

    public DonneesInitiales(ClientRepository clientRepository, GuichetService guichetService) {
        this.clientRepository = clientRepository;
        this.guichetService = guichetService;
    }

    @Override
    public void run(String... args) {
        if (clientRepository.count() > 0) {
            return;
        }
        var camille = client("Morel", "Camille", LocalDate.of(1988, 4, 12), "06 12 40 18 22");
        var hugo = client("Bernard", "Hugo", LocalDate.of(1976, 9, 3), "06 88 17 42 09");
        var lea = client("Petit", "Léa", LocalDate.of(1995, 1, 28), "07 45 20 63 11");

        long courant = compte(camille, TypeCompte.COURANT, "Compte du quotidien");
        long epargne = compte(camille, TypeCompte.EPARGNE, "Réserve");
        long cel = compte(hugo, TypeCompte.EPARGNE_LOGEMENT, "Projet appartement");
        long livret = compte(hugo, TypeCompte.LIVRET_A, null);
        long terme = compte(lea, TypeCompte.A_TERME, "Placement 2026");
        compte(lea, TypeCompte.COURANT, null);

        guichetService.depot(new MouvementRequest(courant, new BigDecimal("2450.00"), "Salaire"));
        guichetService.depot(new MouvementRequest(epargne, new BigDecimal("8200.00"), "Ouverture"));
        guichetService.depot(new MouvementRequest(cel, new BigDecimal("15000.00"), "Apport"));
        guichetService.depot(new MouvementRequest(livret, new BigDecimal("3400.50"), "Ouverture"));
        guichetService.depot(new MouvementRequest(terme, new BigDecimal("10000.00"), "Versement initial"));
        guichetService.retrait(new MouvementRequest(courant, new BigDecimal("120.00"), "Retrait espèces"));
        guichetService.virement(new VirementRequest(courant, epargne, new BigDecimal("300.00"), "Épargne mensuelle"));
    }

    private long client(String nom, String prenom, LocalDate naissance, String telephone) {
        return guichetService.creerClient(new ClientRequest(
                nom, prenom, naissance, prenom.toLowerCase() + "." + nom.toLowerCase() + "@example.fr",
                telephone, "8 place de la Bourse", "Lyon"
        )).id();
    }

    private long compte(long clientId, TypeCompte type, String intitule) {
        return guichetService.ouvrirCompte(new CompteRequest(clientId, type, intitule)).id();
    }
}
