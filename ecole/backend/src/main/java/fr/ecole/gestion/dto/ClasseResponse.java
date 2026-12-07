package fr.ecole.gestion.dto;

import fr.ecole.gestion.model.Classe;

public record ClasseResponse(Long id, String code, String libelle, int ordre, long effectif) {

    public static ClasseResponse from(Classe classe, long effectif) {
        return new ClasseResponse(classe.getId(), classe.getCode(), classe.getLibelle(), classe.getOrdre(), effectif);
    }
}
