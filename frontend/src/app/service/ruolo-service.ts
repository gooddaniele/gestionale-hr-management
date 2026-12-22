import { inject, Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { RuoloRisposta } from '../models/ruolo-risposta';
import { API_URL } from '../api-config';
import { ModificaRuolo } from '../models/modifica-ruolo';

@Injectable({
    providedIn:'root'
})
export class RuoloService {
private http = inject(HttpClient);

getTuttiRuoli(): Observable<RuoloRisposta[]>{
    return this.http.get<RuoloRisposta[]>
    (`${API_URL}/ruolo/list`, { withCredentials: true });
}
patchRuolo(idUtente: number, nuovoRuolo : ModificaRuolo): Observable<ModificaRuolo>{
    return this.http.patch<ModificaRuolo>
    (`${API_URL}/ruolo/cambiaRuolo/${idUtente}`, nuovoRuolo, { withCredentials:true });
}

}
