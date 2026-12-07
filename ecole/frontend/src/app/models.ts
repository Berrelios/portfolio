export type Sexe = 'MASCULIN' | 'FEMININ';

export interface Classe {
  id: number;
  code: string;
  libelle: string;
  ordre: number;
  effectif: number;
}

export interface Eleve {
  id: number;
  nom: string;
  prenom: string;
  dateNaissance: string;
  age: number;
  sexe: Sexe;
  adresse: string | null;
  codePostal: string | null;
  ville: string | null;
  classeId: number;
  classeCode: string;
  classeLibelle: string;
  dateInscription: string;
  nomResponsable: string;
  lienResponsable: string;
  telephoneResponsable: string;
  emailResponsable: string | null;
  remarques: string | null;
}

export interface EleveForm {
  nom: string;
  prenom: string;
  dateNaissance: string;
  sexe: Sexe;
  adresse: string;
  codePostal: string;
  ville: string;
  classeId: number | null;
  dateInscription: string;
  nomResponsable: string;
  lienResponsable: string;
  telephoneResponsable: string;
  emailResponsable: string;
  remarques: string;
}
