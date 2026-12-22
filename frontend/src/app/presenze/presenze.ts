import { Component, inject, ChangeDetectorRef, OnInit } from '@angular/core';
import { GenericTable } from '../shared/generic-table/generic-table';
import { Colonna } from '../models/colonna';
import { PresenzaGiornalieraResponse } from '../models/PresenzeGiornaliereResponse';
import { TimbratureService } from '../service/timbrature.service';
import { HttpErrorResponse } from '@angular/common/http';
import { GenericCard } from '../shared/generic-card/generic-card';

@Component({
  imports: [GenericTable, GenericCard],
  selector: 'app-presenze',
  styleUrl: './presenze.css',
  templateUrl: './presenze.html',
})
export class Presenze implements OnInit {
  
  private timbratureService = inject(TimbratureService);
  private cdr = inject(ChangeDetectorRef);

colonne: Colonna[] = [
  { colonna: 'nome', nomeColonna: 'Nome'},
  { colonna: 'cognome', nomeColonna: 'Cognome'},
  { colonna: 'primaEntrata', nomeColonna: 'ENTRATA'},
  { colonna: 'ultimaUscita', nomeColonna: 'USCITA'},
  { colonna: 'oreLavorate', nomeColonna: 'Ore Lavorate'}
];
elencoPresenze: PresenzaGiornalieraResponse[] = [];
caricamento: boolean = false;
messaggioErrore: string = '';
dataSelezionata: string = new Date().toLocaleDateString('en-CA'); 
dipendenteSelezionato: PresenzaGiornalieraResponse | null = null;
ngOnInit(): void {
  this.caricaPresenze();
}

caricaPresenze(): void {
  //attiviamo lo stato di caricamento
  this.caricamento = true;
  //azzerriamo eventuali errori prsenti
  this.messaggioErrore = '';
  //facciamo la chiamata al backend della lista delle presenze
  this.timbratureService.riepilogoPresenze(this.dataSelezionata).subscribe({
    next: (risposta: PresenzaGiornalieraResponse[]) => {
      console.log('Elenco presenze ricevuto', risposta);
      //salviamo le prsenze ricevute
      this.elencoPresenze = risposta;
      //fermiamo il caricamento
      this.caricamento = false;
      //aggiornimo la vista
      this.cdr.markForCheck();   
     },
     error: (err: HttpErrorResponse) => {
      this.caricamento = false;
      this.messaggioErrore = err.error?.message ??
        'Errore durante il recupero delle presenze';
      console.error('Errore durante il caricamento elle presenze', err);
     this.cdr.markForCheck();
     }
  });
}

selezionaDipendente(dipendente: PresenzaGiornalieraResponse): void {
  this.dipendenteSelezionato = dipendente;
  this.cdr.markForCheck();
}
cambiaData(data: string): void {
  this.dataSelezionata = data;
  this.dipendenteSelezionato = null;
  this.caricaPresenze();
  this.cdr.markForCheck();
}
}
