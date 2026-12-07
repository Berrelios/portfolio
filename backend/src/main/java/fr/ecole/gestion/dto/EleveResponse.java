package fr.ecole.gestion.dto;

import fr.ecole.gestion.model.Eleve;
import fr.ecole.gestion.model.Sexe;
import java.time.LocalDate;
import java.time.Period;

public record EleveResponse(
        Long id,
        String nom,
        String prenom,
        LocalDate dateNaissance,
        int age,
        Sexe sexe,
        String adresse,
        String codePostal,
        String ville,
        Long classeId,
        String classeCode,
        String classeLibelle,
        LocalDate dateInscription,
        String nomResponsable,
        String lienResponsable,
        String telephoneResponsable,
        String emailResponsable,
        String remarques
) {

    public static EleveResponse from(Eleve eleve) {
        int age = Period.between(eleve.getDateNaissance(), LocalDate.now()).getYears();
        return new EleveResponse(
                eleve.getId(),
                eleve.getNom(),
                eleve.getPrenom(),
                eleve.getDateNaissance(),
                age,
                eleve.getSexe(),
                eleve.getAdresse(),
                eleve.getCodePostal(),
                eleve.getVille(),
                eleve.getClasse().getId(),
                eleve.getClasse().getCode(),
                eleve.getClasse().getLibelle(),
                eleve.getDateInscription(),
                eleve.getNomResponsable(),
                eleve.getLienResponsable(),
                eleve.getTelephoneResponsable(),
                eleve.getEmailResponsable(),
                eleve.getRemarques()
        );
    }
}
