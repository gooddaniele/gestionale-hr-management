import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { FraseDelGiorno } from '../models/FraseDelGiorno';
import { HttpParams } from '@angular/common/http';

// Struttura originale della risposta restituita dall'API
interface RispostaApi {
  items: {
    title: string;
    speaker: {
      name: string;
    };
    url: string;
  }[];
}
// Dati della frase salvata temporaneamente nel browser
interface CacheFrase {
  frase: FraseDelGiorno;
  data: string;
  timestamp: number;
}
@Injectable({
  providedIn: 'root'
})
export class FraseDelGiornoService {

  private http = inject(HttpClient);

  private readonly API_URL =
    'https://behindthequotes.com/api/v1/quotes/today';


getFraseDelGiorno(): Observable<FraseDelGiorno> {

  // Recuperiamo la data locale nel formato YYYY-MM-DD
  const oggi = new Date();
  const data = [
    oggi.getFullYear(),
    String(oggi.getMonth() + 1).padStart(2, '0'),
    String(oggi.getDate()).padStart(2, '0')
  ].join('-');

  // Alterniamo italiano e inglese ogni giorno
  const giorniPassati = Math.floor(
    new Date(oggi.getFullYear(), oggi.getMonth(), oggi.getDate()).getTime()
    / 86400000
  );

  const lingua: 'it' | 'en' =
    giorniPassati % 2 === 0 ? 'it' : 'en';

  const chiaveCache = 'frase-del-giorno';

  // Controlliamo se abbiamo già una frase valida
  const cacheSalvata = localStorage.getItem(chiaveCache);

  if (cacheSalvata) {
    const cache: CacheFrase = JSON.parse(cacheSalvata);

    const cacheValida =
      cache.data === data &&
      cache.frase.lingua === lingua &&
      Date.now() - cache.timestamp < 60 * 60 * 1000;

    if (cacheValida) {
      return new Observable(subscriber => {
        subscriber.next(cache.frase);
        subscriber.complete();
      });
    }
  }

  // Prepariamo i parametri della richiesta
  const params = new HttpParams()
    .set('lang', lingua)
    .set('day', data)
    .set('ref', 'organizer');

  return this.http.get<RispostaApi>(this.API_URL, { params }).pipe(

    // Trasformiamo la risposta API nel nostro modello
    map(risposta => {
      const elemento = risposta.items[0];

      const frase: FraseDelGiorno = {
        testo: elemento.title,
        autore: elemento.speaker.name,
        lingua: lingua,
        url: elemento.url
      };

      // Salviamo la frase nel browser
      const cache: CacheFrase = {
        frase: frase,
        data: data,
        timestamp: Date.now()
      };

      localStorage.setItem(chiaveCache, JSON.stringify(cache));

      return frase;
    })
  );
}


}
