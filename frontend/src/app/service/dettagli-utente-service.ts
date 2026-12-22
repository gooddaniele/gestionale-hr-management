import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DettagliUtenteResponse } from '../models/dettagliUtenteResponse';
import { API_URL } from '../api-config';
import { UtenteResponse } from '../models/utente-response';
import { FotoProfiloResponse } from '../models/FotoProfiloResponse';
@Injectable({
   providedIn: 'root',
})
export class DettagliUtenteService {
    http= inject(HttpClient);
   
    getMieiDettagli(): Observable<DettagliUtenteResponse> {
     return this.http.get<DettagliUtenteResponse>(`${API_URL}/dettagliUtente/miei-dettagli`);
    }

    // Salva o aggiorna la foto profilo dell'utente autenticato
salvaMiaFoto(fotoProfilo: string): Observable<FotoProfiloResponse> {
  return this.http.post<FotoProfiloResponse>(
    `${API_URL}/dettagliUtente/mia-foto`,
    { fotoProfilo }
  );
}

// Recupera la foto profilo dell'utente autenticato
getMiaFoto(): Observable<FotoProfiloResponse> {
  return this.http.get<FotoProfiloResponse>(
    `${API_URL}/dettagliUtente/mia-foto`
  );
}


     return this.http.get<DettagliUtenteResponse>(`${API_URL}/dettagliUtente/mieiDettagli/`);
    }
    getDipendentiInFerie(): Observable<UtenteResponse[]> {
        return this.http.get<UtenteResponse[]>(`${API_URL}/dettagliUtente/dipendentiinferie`); 
    }
    getDettagliUtente(id:number): Observable<DettagliUtenteResponse>{
        return this.http.get<DettagliUtenteResponse>(`${API_URL}/dettagliUtente/dettagliutente/${id}`);
    } 
}
