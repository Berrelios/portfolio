package fr.ecole.gestion.config;

import fr.ecole.gestion.model.Classe;
import fr.ecole.gestion.model.Eleve;
import fr.ecole.gestion.model.Sexe;
import fr.ecole.gestion.repository.ClasseRepository;
import fr.ecole.gestion.repository.EleveRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DonneesInitiales implements CommandLineRunner {

    private final ClasseRepository classeRepository;
    private final EleveRepository eleveRepository;

    public DonneesInitiales(ClasseRepository classeRepository, EleveRepository eleveRepository) {
        this.classeRepository = classeRepository;
        this.eleveRepository = eleveRepository;
    }

    @Override
    public void run(String... args) {
        if (classeRepository.count() > 0) {
            return;
        }

        Classe cp = classe("CP", "Cours préparatoire", 1);
        Classe ce1 = classe("CE1", "Cours élémentaire 1", 2);
        Classe ce2 = classe("CE2", "Cours élémentaire 2", 3);
        Classe cm1 = classe("CM1", "Cours moyen 1", 4);
        Classe cm2 = classe("CM2", "Cours moyen 2", 5);

        eleve("Martin", "Léa", LocalDate.of(2020, 3, 12), Sexe.FEMININ, cp, "Camille Martin", "Mère", "06 12 45 78 90");
        eleve("Bernard", "Hugo", LocalDate.of(2019, 11, 4), Sexe.MASCULIN, cp, "Nicolas Bernard", "Père", "06 18 22 41 03");
        eleve("Petit", "Inès", LocalDate.of(2020, 6, 28), Sexe.FEMININ, cp, "Sarah Petit", "Mère", "07 44 19 80 21");
        eleve("Moreau", "Adam", LocalDate.of(2019, 9, 15), Sexe.MASCULIN, cp, "Julie Moreau", "Mère", "06 55 10 33 72");

        eleve("Laurent", "Chloé", LocalDate.of(2018, 4, 9), Sexe.FEMININ, ce1, "Émilie Laurent", "Mère", "06 23 88 14 55");
        eleve("Simon", "Louis", LocalDate.of(2018, 1, 21), Sexe.MASCULIN, ce1, "Thomas Simon", "Père", "06 90 12 67 44");
        eleve("Michel", "Jade", LocalDate.of(2019, 2, 2), Sexe.FEMININ, ce1, "Audrey Michel", "Mère", "07 11 63 28 09");
        eleve("Garcia", "Noah", LocalDate.of(2018, 8, 30), Sexe.MASCULIN, ce1, "Laura Garcia", "Mère", "06 41 77 20 18");

        eleve("Roux", "Manon", LocalDate.of(2017, 5, 17), Sexe.FEMININ, ce2, "Sophie Roux", "Mère", "06 32 54 91 06");
        eleve("Fournier", "Gabriel", LocalDate.of(2017, 10, 8), Sexe.MASCULIN, ce2, "Marc Fournier", "Père", "06 78 03 45 91");
        eleve("Girard", "Emma", LocalDate.of(2018, 1, 19), Sexe.FEMININ, ce2, "Claire Girard", "Mère", "07 62 18 40 33");
        eleve("Bonnet", "Raphaël", LocalDate.of(2017, 7, 3), Sexe.MASCULIN, ce2, "Hélène Bonnet", "Mère", "06 14 29 87 50");

        eleve("Dupont", "Lina", LocalDate.of(2016, 3, 25), Sexe.FEMININ, cm1, "Karine Dupont", "Mère", "06 88 21 04 73");
        eleve("Lambert", "Ethan", LocalDate.of(2016, 12, 11), Sexe.MASCULIN, cm1, "David Lambert", "Père", "06 27 65 13 48");
        eleve("Fontaine", "Alice", LocalDate.of(2016, 6, 6), Sexe.FEMININ, cm1, "Nathalie Fontaine", "Mère", "07 03 49 22 81");
        eleve("Chevalier", "Maël", LocalDate.of(2017, 2, 14), Sexe.MASCULIN, cm1, "Paul Chevalier", "Père", "06 51 36 90 12");

        eleve("Robin", "Camille", LocalDate.of(2015, 9, 1), Sexe.FEMININ, cm2, "Isabelle Robin", "Mère", "06 19 74 28 60");
        eleve("Garnier", "Arthur", LocalDate.of(2015, 4, 22), Sexe.MASCULIN, cm2, "Céline Garnier", "Mère", "06 42 08 55 37");
        eleve("Caron", "Juliette", LocalDate.of(2015, 11, 30), Sexe.FEMININ, cm2, "Olivier Caron", "Père", "07 28 61 94 05");
        eleve("Perrin", "Sacha", LocalDate.of(2016, 1, 7), Sexe.MASCULIN, cm2, "Anne Perrin", "Mère", "06 73 15 40 29");
    }

    private Classe classe(String code, String libelle, int ordre) {
        Classe classe = new Classe();
        classe.setCode(code);
        classe.setLibelle(libelle);
        classe.setOrdre(ordre);
        return classeRepository.save(classe);
    }

    private void eleve(
            String nom,
            String prenom,
            LocalDate dateNaissance,
            Sexe sexe,
            Classe classe,
            String responsable,
            String lien,
            String telephone
    ) {
        Eleve eleve = new Eleve();
        eleve.setNom(nom);
        eleve.setPrenom(prenom);
        eleve.setDateNaissance(dateNaissance);
        eleve.setSexe(sexe);
        eleve.setAdresse("12 rue des Écoles");
        eleve.setCodePostal("75011");
        eleve.setVille("Paris");
        eleve.setClasse(classe);
        eleve.setDateInscription(LocalDate.of(2026, 9, 1));
        eleve.setNomResponsable(responsable);
        eleve.setLienResponsable(lien);
        eleve.setTelephoneResponsable(telephone);
        eleve.setEmailResponsable(prenom.toLowerCase() + "." + nom.toLowerCase() + "@example.fr");
        eleveRepository.save(eleve);
    }
}
