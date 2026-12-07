package fr.ecole.gestion.service;

import fr.ecole.gestion.dto.ClasseResponse;
import fr.ecole.gestion.dto.EleveRequest;
import fr.ecole.gestion.dto.EleveResponse;
import fr.ecole.gestion.exception.ResourceNotFoundException;
import fr.ecole.gestion.model.Classe;
import fr.ecole.gestion.model.Eleve;
import fr.ecole.gestion.repository.ClasseRepository;
import fr.ecole.gestion.repository.EleveRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EcoleService {

    private final ClasseRepository classeRepository;
    private final EleveRepository eleveRepository;

    public EcoleService(ClasseRepository classeRepository, EleveRepository eleveRepository) {
        this.classeRepository = classeRepository;
        this.eleveRepository = eleveRepository;
    }

    @Transactional(readOnly = true)
    public List<ClasseResponse> listerClasses() {
        return classeRepository.findAll().stream()
                .sorted((a, b) -> Integer.compare(a.getOrdre(), b.getOrdre()))
                .map(classe -> ClasseResponse.from(classe, eleveRepository.countByClasseId(classe.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EleveResponse> rechercherEleves(Long classeId, String q) {
        String terme = q == null || q.isBlank() ? null : q.trim();
        return eleveRepository.rechercher(classeId, terme).stream()
                .map(EleveResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EleveResponse obtenirEleve(Long id) {
        return EleveResponse.from(trouverEleve(id));
    }

    public EleveResponse creerEleve(EleveRequest request) {
        Eleve eleve = new Eleve();
        appliquer(eleve, request);
        return EleveResponse.from(eleveRepository.save(eleve));
    }

    public EleveResponse modifierEleve(Long id, EleveRequest request) {
        Eleve eleve = trouverEleve(id);
        appliquer(eleve, request);
        return EleveResponse.from(eleveRepository.save(eleve));
    }

    public void supprimerEleve(Long id) {
        Eleve eleve = trouverEleve(id);
        eleveRepository.delete(eleve);
    }

    private Eleve trouverEleve(Long id) {
        return eleveRepository.findWithClasseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Élève introuvable."));
    }

    private void appliquer(Eleve eleve, EleveRequest request) {
        Classe classe = classeRepository.findById(request.classeId())
                .orElseThrow(() -> new ResourceNotFoundException("Classe introuvable."));
        eleve.setNom(request.nom().trim());
        eleve.setPrenom(request.prenom().trim());
        eleve.setDateNaissance(request.dateNaissance());
        eleve.setSexe(request.sexe());
        eleve.setAdresse(videEnNull(request.adresse()));
        eleve.setCodePostal(videEnNull(request.codePostal()));
        eleve.setVille(videEnNull(request.ville()));
        eleve.setClasse(classe);
        eleve.setDateInscription(request.dateInscription());
        eleve.setNomResponsable(request.nomResponsable().trim());
        eleve.setLienResponsable(request.lienResponsable().trim());
        eleve.setTelephoneResponsable(request.telephoneResponsable().trim());
        eleve.setEmailResponsable(videEnNull(request.emailResponsable()));
        eleve.setRemarques(videEnNull(request.remarques()));
    }

    private String videEnNull(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        return valeur.trim();
    }
}
