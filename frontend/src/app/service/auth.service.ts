import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginRequest } from '../models/login-requests';
import { UtenteResponse } from '../models/utente-response';
import { RegistrazioneRequest } from '../models/registrazione-requests';
import { API_URL } from '../api-config';
import { TokenResponse } from '../models/TokenResponse';


@Injectable({
   providedIn: 'root' 
})
export class AuthService {

private http = inject(HttpClient);

    login(dati: LoginRequest): Observable<TokenResponse> {
      return this.http.post<TokenResponse>(`${API_URL}/auth/login`, dati);
    }
    
    logout(): void {
      localStorage.removeItem("utente");
      localStorage.removeItem('token');
    }

    registrazione(dati: RegistrazioneRequest): Observable<UtenteResponse> {
      return this.http.post<UtenteResponse>(`${API_URL}/auth/registrazione`, dati);
    }

    getUtenteAutenticato(): Observable<UtenteResponse> {
     return this.http.get<UtenteResponse>(`${API_URL}/auth/me`);
    }

}
