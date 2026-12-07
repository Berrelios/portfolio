package fr.banque.guichet.service;

import fr.banque.guichet.dto.Dtos.ClientRequest;
import fr.banque.guichet.dto.Dtos.ClientResponse;
import fr.banque.guichet.dto.Dtos.CompteRequest;
import fr.banque.guichet.dto.Dtos.CompteResponse;
import fr.banque.guichet.dto.Dtos.EncoursType;
import fr.banque.guichet.dto.Dtos.MouvementRequest;
import fr.banque.guichet.dto.Dtos.OperationResponse;
import fr.banque.guichet.dto.Dtos.TableauDeBord;
import fr.banque.guichet.dto.Dtos.TypeCompteResponse;
import fr.banque.guichet.dto.Dtos.VirementRequest;
import fr.banque.guichet.exception.IntrouvableException;
import fr.banque.guichet.exception.RegleMetierException;
import fr.banque.guichet.model.Client;
import fr.banque.guichet.model.Compte;
import fr.banque.guichet.model.Operation;
import fr.banque.guichet.model.TypeCompte;
import fr.banque.guichet.model.TypeOperation;
import fr.banque.guichet.repository.ClientRepository;
import fr.banque.guichet.repository.CompteRepository;
import fr.banque.guichet.repository.OperationRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GuichetService {

    private final ClientRepository clientRepository;
    private final CompteRepository compteRepository;
    private final OperationRepository operationRepository;

    public GuichetService(
            ClientRepository clientRepository,
            CompteRepository compteRepository,
            OperationRepository operationRepository
    ) {
        this.clientRepository = clientRepository;
        this.compteRepository = compteRepository;
        this.operationRepository = operationRepository;
    }

    @Transactional(readOnly = true)
    public List<TypeCompteResponse> types() {
        return Arrays.stream(TypeCompte.values()).map(TypeCompteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> clients(String q) {
        String terme = q == null || q.isBlank() ? null : q.trim();
        return clientRepository.rechercher(terme).stream()
                .map(client -> {
                    List<Compte> comptes = compteRepository.findByClientId(client.getId());
                    BigDecimal encours = comptes.stream()
                            .map(Compte::getSolde)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return ClientResponse.from(client, comptes.size(), encours);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse client(Long id) {
        Client client = trouverClient(id);
        List<Compte> comptes = compteRepository.findByClientId(id);
        BigDecimal encours = comptes.stream().map(Compte::getSolde).reduce(BigDecimal.ZERO, BigDecimal::add);
        return ClientResponse.from(client, comptes.size(), encours);
    }

    public ClientResponse creerClient(ClientRequest request) {
        Client client = new Client();
        client.setNom(request.nom().trim());
        client.setPrenom(request.prenom().trim());
        client.setDateNaissance(request.dateNaissance());
        client.setEmail(vide(request.email()));
        client.setTelephone(request.telephone().trim());
        client.setAdresse(vide(request.adresse()));
        client.setVille(vide(request.ville()));
        Client sauve = clientRepository.save(client);
        return ClientResponse.from(sauve, 0, BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public List<CompteResponse> comptes(Long clientId) {
        List<Compte> comptes = clientId == null
                ? compteRepository.findAllWithClient()
                : compteRepository.findByClientId(clientId);
        return comptes.stream().map(CompteResponse::from).toList();
    }

    public CompteResponse ouvrirCompte(CompteRequest request) {
        Client client = trouverClient(request.clientId());
        TypeCompte type = request.type();
        Compte compte = new Compte();
        compte.setNumero("TMP-" + UUID.randomUUID());
        compte.setIntitule(intitule(request.intitule(), type));
        compte.setType(type);
        compte.setSolde(BigDecimal.ZERO.setScale(2));
        compte.setDecouvertAutorise(type.getDecouvertAutorise());
        compte.setTaux(type.getTaux());
        compte.setDateOuverture(LocalDate.now());
        compte.setClient(client);
        Compte sauve = compteRepository.saveAndFlush(compte);
        sauve.setNumero(type.getPrefixe() + String.format("%06d", sauve.getId()));
        return CompteResponse.from(compteRepository.save(sauve));
    }

    public OperationResponse depot(MouvementRequest request) {
        Compte compte = trouverCompte(request.compteId());
        compte.setSolde(compte.getSolde().add(request.montant()));
        return OperationResponse.from(ecrire(compte, TypeOperation.DEPOT, request.montant(), request.libelle(), "Dépôt au guichet", null));
    }

    public OperationResponse retrait(MouvementRequest request) {
        Compte compte = trouverCompte(request.compteId());
        verifierDisponible(compte, request.montant());
        compte.setSolde(compte.getSolde().subtract(request.montant()));
        return OperationResponse.from(ecrire(compte, TypeOperation.RETRAIT, request.montant(), request.libelle(), "Retrait au guichet", null));
    }

    public List<OperationResponse> virement(VirementRequest request) {
        if (request.compteSourceId().equals(request.compteDestinationId())) {
            throw new RegleMetierException("Le virement doit relier deux comptes différents.");
        }
        Compte source = trouverCompte(request.compteSourceId());
        Compte destination = trouverCompte(request.compteDestinationId());
        verifierDisponible(source, request.montant());
        source.setSolde(source.getSolde().subtract(request.montant()));
        destination.setSolde(destination.getSolde().add(request.montant()));
        String libelle = libelle(request.libelle(), "Virement");
        Operation emis = ecrire(source, TypeOperation.VIREMENT_EMIS, request.montant(), libelle, libelle, destination.getNumero());
        Operation recu = ecrire(destination, TypeOperation.VIREMENT_RECU, request.montant(), libelle, libelle, source.getNumero());
        return List.of(OperationResponse.from(emis), OperationResponse.from(recu));
    }

    @Transactional(readOnly = true)
    public List<OperationResponse> operations(Long compteId) {
        trouverCompte(compteId);
        return operationRepository.findByCompteId(compteId).stream().map(OperationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TableauDeBord tableau() {
        List<Compte> comptes = compteRepository.findAllWithClient();
        BigDecimal encours = comptes.stream().map(Compte::getSolde).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<EncoursType> parType = Arrays.stream(TypeCompte.values()).map(type -> {
            List<Compte> duType = comptes.stream().filter(compte -> compte.getType() == type).toList();
            BigDecimal somme = duType.stream().map(Compte::getSolde).reduce(BigDecimal.ZERO, BigDecimal::add);
            return new EncoursType(type, type.getLibelle(), duType.size(), somme);
        }).toList();
        List<OperationResponse> dernieres = operationRepository.findRecent().stream()
                .limit(8)
                .map(OperationResponse::from)
                .toList();
        return new TableauDeBord(clientRepository.count(), comptes.size(), encours, parType, dernieres);
    }

    private void verifierDisponible(Compte compte, BigDecimal montant) {
        BigDecimal plancher = compte.getDecouvertAutorise().negate();
        if (compte.getSolde().subtract(montant).compareTo(plancher) < 0) {
            throw new RegleMetierException("Solde insuffisant sur le compte " + compte.getNumero() + ".");
        }
    }

    private Operation ecrire(
            Compte compte,
            TypeOperation type,
            BigDecimal montant,
            String libelleSaisi,
            String libelleDefaut,
            String contrepartie
    ) {
        Operation operation = new Operation();
        operation.setDateOperation(LocalDateTime.now());
        operation.setType(type);
        operation.setMontant(montant);
        operation.setLibelle(libelle(libelleSaisi, libelleDefaut));
        operation.setCompte(compte);
        operation.setCompteContrepartie(contrepartie);
        return operationRepository.save(operation);
    }

    private Client trouverClient(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new IntrouvableException("Client introuvable."));
    }

    private Compte trouverCompte(Long id) {
        return compteRepository.findById(id).orElseThrow(() -> new IntrouvableException("Compte introuvable."));
    }

    private String intitule(String saisi, TypeCompte type) {
        return saisi == null || saisi.isBlank() ? type.getLibelle() : saisi.trim();
    }

    private String libelle(String saisi, String defaut) {
        return saisi == null || saisi.isBlank() ? defaut : saisi.trim();
    }

    private String vide(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
