package fr.banque.guichet.dto;

import fr.banque.guichet.model.Client;
import fr.banque.guichet.model.Compte;
import fr.banque.guichet.model.Operation;
import fr.banque.guichet.model.TypeCompte;
import fr.banque.guichet.model.TypeOperation;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class Dtos {

    private Dtos() {
    }

    public record TypeCompteResponse(TypeCompte code, String libelle, BigDecimal taux, BigDecimal decouvertAutorise) {

        public static TypeCompteResponse from(TypeCompte type) {
            return new TypeCompteResponse(type, type.getLibelle(), type.getTaux(), type.getDecouvertAutorise());
        }
    }

    public record ClientRequest(
            @NotBlank @Size(max = 80) String nom,
            @NotBlank @Size(max = 80) String prenom,
            @NotNull @Past LocalDate dateNaissance,
            @Size(max = 120) String email,
            @NotBlank @Size(max = 20) String telephone,
            @Size(max = 160) String adresse,
            @Size(max = 80) String ville
    ) {
    }

    public record ClientResponse(
            Long id,
            String nom,
            String prenom,
            LocalDate dateNaissance,
            String email,
            String telephone,
            String adresse,
            String ville,
            int nombreComptes,
            BigDecimal encours
    ) {
        public static ClientResponse from(Client client, int nombreComptes, BigDecimal encours) {
            return new ClientResponse(
                    client.getId(),
                    client.getNom(),
                    client.getPrenom(),
                    client.getDateNaissance(),
                    client.getEmail(),
                    client.getTelephone(),
                    client.getAdresse(),
                    client.getVille(),
                    nombreComptes,
                    encours
            );
        }
    }

    public record CompteRequest(
            @NotNull Long clientId,
            @NotNull TypeCompte type,
            @Size(max = 80) String intitule
    ) {
    }

    public record CompteResponse(
            Long id,
            String numero,
            String intitule,
            TypeCompte type,
            String typeLibelle,
            BigDecimal solde,
            BigDecimal decouvertAutorise,
            BigDecimal taux,
            LocalDate dateOuverture,
            Long clientId,
            String clientNom
    ) {
        public static CompteResponse from(Compte compte) {
            Client client = compte.getClient();
            return new CompteResponse(
                    compte.getId(),
                    compte.getNumero(),
                    compte.getIntitule(),
                    compte.getType(),
                    compte.getType().getLibelle(),
                    compte.getSolde(),
                    compte.getDecouvertAutorise(),
                    compte.getTaux(),
                    compte.getDateOuverture(),
                    client.getId(),
                    client.getPrenom() + " " + client.getNom()
            );
        }
    }

    public record MouvementRequest(
            @NotNull Long compteId,
            @NotNull @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0.")
            @Digits(integer = 12, fraction = 2, message = "Le montant est invalide.")
            BigDecimal montant,
            @Size(max = 160) String libelle
    ) {
    }

    public record VirementRequest(
            @NotNull Long compteSourceId,
            @NotNull Long compteDestinationId,
            @NotNull @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0.")
            @Digits(integer = 12, fraction = 2, message = "Le montant est invalide.")
            BigDecimal montant,
            @Size(max = 160) String libelle
    ) {
    }

    public record OperationResponse(
            Long id,
            LocalDateTime dateOperation,
            TypeOperation type,
            BigDecimal montant,
            String libelle,
            Long compteId,
            String numeroCompte,
            String compteContrepartie
    ) {
        public static OperationResponse from(Operation operation) {
            return new OperationResponse(
                    operation.getId(),
                    operation.getDateOperation(),
                    operation.getType(),
                    operation.getMontant(),
                    operation.getLibelle(),
                    operation.getCompte().getId(),
                    operation.getCompte().getNumero(),
                    operation.getCompteContrepartie()
            );
        }
    }

    public record EncoursType(TypeCompte code, String libelle, long nombre, BigDecimal encours) {
    }

    public record TableauDeBord(
            long nombreClients,
            long nombreComptes,
            BigDecimal encours,
            List<EncoursType> parType,
            List<OperationResponse> dernieresOperations
    ) {
    }
}
