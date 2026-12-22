export interface PresenzaGiornalieraResponse {
  idUtente: number;
  nome: string;
  cognome: string;
  primaEntrata: string;
  ultimaUscita: string | null;
  minutiLavorati: number;
  oreLavorate: string;
}