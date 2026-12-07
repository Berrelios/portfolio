package fr.ecole.gestion.dto;

import fr.ecole.gestion.model.Sexe;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record EleveRequest(
        @NotBlank @Size(max = 80) String nom,
        @NotBlank @Size(max = 80) String prenom,
        @NotNull @Past LocalDate dateNaissance,
        @NotNull Sexe sexe,
        @Size(max = 160) String adresse,
        @Pattern(regexp = "^$|^[0-9]{5}$", message = "Le code postal doit contenir 5 chiffres") String codePostal,
        @Size(max = 80) String ville,
        @NotNull Long classeId,
        @NotNull LocalDate dateInscription,
        @NotBlank @Size(max = 120) String nomResponsable,
        @NotBlank @Size(max = 40) String lienResponsable,
        @NotBlank @Size(max = 20) String telephoneResponsable,
        @Pattern(regexp = "^$|^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Adresse e-mail invalide")
        @Size(max = 120) String emailResponsable,
        @Size(max = 500) String remarques
) {
}
