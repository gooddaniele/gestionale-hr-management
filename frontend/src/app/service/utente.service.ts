import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL } from '../api-config';
import { Observable } from 'rxjs';
import { UtenteResponse } from '../models/utente-response';
import { CambioPasswordRequest } from '../models/CambioPasswordRequest';
import { ModificaUtente } from '../models/modifica-utente';

@Injectable({
    providedIn:'root'
})
export class UtenteService {

    private http = inject(HttpClient);

    getDipendenti(): Observable<UtenteResponse[]> {
        return this.http.get<UtenteResponse[]>(`${API_URL}/utenti/list`, 
            { withCredentials: true });
    }
    patchStatoDipendente(id : number, isAttivo : boolean):Observable<boolean>{
        return this.http.patch<boolean>(`${API_URL}/utenti/cambiaAttivitaUtente/${id}`, 
            isAttivo, { withCredentials: true });
    }
    getDipendente(id: number): Observable<UtenteResponse> {
      return this.http.get<UtenteResponse>(`${API_URL}/utenti/${id}`, { withCredentials: true });
    }
  
  getDipendenteByRuolo(ruoloID: number): Observable<UtenteResponse[]> {
    return this.http.get<UtenteResponse[]>(
    `${API_URL}/utenti/mostraDipendentiXRuolo/${ruoloID}`,
    { withCredentials: true }
  );
  }
  patchNomeCognomeEmail(utente: ModificaUtente): Observable<string>{
    return this.http.patch<string>(`${API_URL}/utenti/modificautente`,utente, {responseType:"text", withCredentials: true}
    ); 
  }
  cambiaPassword(dati: CambioPasswordRequest): Observable<string> {
  return this.http.patch(
    `${API_URL}/utenti/cambia-password`,
    dati,
    {
      responseType: 'text',
      withCredentials: true
    }
  );
}
}
/*@PatchMapping("/modificautente")
   public String updateUtente(@RequestBody @Valid ModificaUtenteDTO dto){
    return utenteService.modificaUtente(dto);
   } */