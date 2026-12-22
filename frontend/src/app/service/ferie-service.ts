import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { API_URL } from '../api-config';
import { Ferie } from '../models/ferie';
import { ApprovazioneFerie } from '../models/approvazione-ferie';
@Injectable({
    providedIn: 'root'
})

export class FerieService {
    private http = inject(HttpClient);
    getTutteFerie(): Observable<Ferie[]> {
        return this.http.get<Ferie[]>(`${API_URL}/ferie/tutte`);
    }
    modificaStatoFerie(dto: ApprovazioneFerie): Observable<string>{
        return this.http.patch<string>(`${API_URL}/ferie/modificaStato`, dto, 
            { responseType: "text" })
    }
}
