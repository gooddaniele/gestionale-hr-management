export interface UtenteResponse {
    id: number,
    nome: string,
    cognome: string,
    email: string,
    attivo: boolean,
    ruoloId: number, 
    giorniFerie: number,
}