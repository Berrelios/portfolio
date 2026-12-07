export type TypeCompte = 'COURANT' | 'EPARGNE' | 'EPARGNE_LOGEMENT' | 'LIVRET_A' | 'A_TERME';
export type TypeOperation = 'DEPOT' | 'RETRAIT' | 'VIREMENT_EMIS' | 'VIREMENT_RECU';

export interface TypeCompteInfo {
  code: TypeCompte;
  libelle: string;
  taux: number;
  decouvertAutorise: number;
}

export interface Client {
  id: number;
  nom: string;
  prenom: string;
  dateNaissance: string;
  email: string | null;
  telephone: string;
  adresse: string | null;
  ville: string | null;
  nombreComptes: number;
  encours: number;
}

export interface Compte {
  id: number;
  numero: string;
  intitule: string;
  type: TypeCompte;
  typeLibelle: string;
  solde: number;
  decouvertAutorise: number;
  taux: number;
  dateOuverture: string;
  clientId: number;
  clientNom: string;
}

export interface Operation {
  id: number;
  dateOperation: string;
  type: TypeOperation;
  montant: number;
  libelle: string;
  compteId: number;
  numeroCompte: string;
  compteContrepartie: string | null;
}

export interface Tableau {
  nombreClients: number;
  nombreComptes: number;
  encours: number;
  parType: { code: TypeCompte; libelle: string; nombre: number; encours: number }[];
  dernieresOperations: Operation[];
}

export function euros(montant: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(montant);
}

export function libelleOperation(type: TypeOperation): string {
  switch (type) {
    case 'DEPOT': return 'Dépôt';
    case 'RETRAIT': return 'Retrait';
    case 'VIREMENT_EMIS': return 'Virement émis';
    case 'VIREMENT_RECU': return 'Virement reçu';
  }
}
