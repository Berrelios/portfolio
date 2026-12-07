package fr.banque.guichet.model;

import java.math.BigDecimal;

public enum TypeCompte {
    COURANT("Compte courant", "CC", new BigDecimal("0.00"), new BigDecimal("500.00")),
    EPARGNE("Compte épargne", "CE", new BigDecimal("2.00"), BigDecimal.ZERO),
    EPARGNE_LOGEMENT("Compte épargne logement", "CEL", new BigDecimal("1.50"), BigDecimal.ZERO),
    LIVRET_A("Livret A", "LA", new BigDecimal("2.40"), BigDecimal.ZERO),
    A_TERME("Compte à terme", "CT", new BigDecimal("3.00"), BigDecimal.ZERO);

    private final String libelle;
    private final String prefixe;
    private final BigDecimal taux;
    private final BigDecimal decouvertAutorise;

    TypeCompte(String libelle, String prefixe, BigDecimal taux, BigDecimal decouvertAutorise) {
        this.libelle = libelle;
        this.prefixe = prefixe;
        this.taux = taux;
        this.decouvertAutorise = decouvertAutorise;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getPrefixe() {
        return prefixe;
    }

    public BigDecimal getTaux() {
        return taux;
    }

    public BigDecimal getDecouvertAutorise() {
        return decouvertAutorise;
    }
}
