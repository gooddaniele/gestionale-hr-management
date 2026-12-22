import { HttpClient } from '@angular/common/http';
import { Injectable, inject} from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-config';
import { TimbraturaRequest } from '../models/timbraturaRequest';
import { TimbraturaResponse } from '../models/timbraturaResponse';
import { OreGiornaliereResponse } from '../models/oreGiornaliereResponse';
import { OrePeriodoResponse } from '../models/orePeriodoResponse';
import { PresenzaGiornalieraResponse } from '../models/PresenzeGiornaliereResponse';


@Injectable({
    providedIn: 'root'
})
export class TimbratureService {

    private http = inject(HttpClient);

    //chiamata per doTimbratura()
    timbra(dati: TimbraturaRequest): Observable<string> {
        return this.http.post( `${API_URL}/timbratura/timbra`, dati,
    { responseType: 'text' });
    }

    getTimbrature(): Observable<TimbraturaResponse[]> {
        return this.http.get<TimbraturaResponse[]>( `${API_URL}/timbratura/mostraTimbratureDipendente`);
    }

    getOreGiornaliere(id: number, data: string): Observable<OreGiornaliereResponse> {
        return this.http.get<OreGiornaliereResponse>(`${API_URL}/timbratura/oreLavorate/${id}?data=${data}`);
    }

    getOrePeriodo(id: number, dataInizio: string, dataFine: string): Observable<OrePeriodoResponse[]> {
        return this.http.get<OrePeriodoResponse[]>(`${API_URL}/timbratura/periodoOreLavorate/${id}?dataInizio=${dataInizio}&dataFine=${dataFine}`);
    }

    riepilogoPresenze(data: string): Observable<PresenzaGiornalieraResponse[]> {
         return this.http.get<PresenzaGiornalieraResponse[]>(`${API_URL}/timbratura/riepilogoPresenze?data=${data}`);
    }

    getPresenti(): Observable<PresenzaGiornalieraResponse[]> {
    return this.http.get<PresenzaGiornalieraResponse[]>(`${API_URL}/timbratura/presenti`);
    }

}