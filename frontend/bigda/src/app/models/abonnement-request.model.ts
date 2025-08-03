export interface AbonnementRequest {
  idOffre: number;
  idUtilisateur: string;
  typeAbonnement: string; // ex: "NOUVEAU" ou "RENOUVELLEMENT"
}
