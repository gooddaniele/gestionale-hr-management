import { Component, inject, OnInit, ChangeDetectorRef, OnDestroy, ModelFunction } from '@angular/core';
import { GenericCard } from '../shared/generic-card/generic-card';
import { DatePipe } from '@angular/common';
import { TimbratureService } from '../service/timbrature.service';
import { TimbraturaRequest } from '../models/timbraturaRequest';
import { HttpErrorResponse } from '@angular/common/http';
import { TimbraturaResponse } from '../models/timbraturaResponse';
import { Colonna } from '../models/colonna';
import { GenericTable } from '../shared/generic-table/generic-table';
import { AuthService } from '../service/auth.service';
import { OreGiornaliereResponse } from '../models/oreGiornaliereResponse';
import { UtenteResponse } from '../models/utente-response';
import { FraseDelGiornoService } from '../service/frase-del-giorno.service';
import { FraseDelGiorno } from '../models/FraseDelGiorno';

type modalitàFiltro = 'giorno' | 'periodo';

@Component({
  imports: [GenericCard, DatePipe, GenericTable],
  standalone: true,
  selector: 'app-dashboard',
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})

export class Dashboard implements OnInit, OnDestroy {

  private timbratureService = inject(TimbratureService);
  private cdr = inject(ChangeDetectorRef);
  private intervalloOrologio?: ReturnType<typeof setInterval>;
  private authService = inject(AuthService);
  private fraseService = inject(FraseDelGiornoService);
  fraseDelGiorno: FraseDelGiorno | null = null;
  oreGiornaliere: OreGiornaliereResponse | null = null;
  idUtente: number | null = null;
  dataOggi: Date = new Date();
  inServizio: boolean = false;
  timbrature: TimbraturaResponse[] = [];
  timbratureOriginali: TimbraturaResponse[]=[];
  dataSelezionata: string = new Date().toLocaleDateString('en-CA');
  oraAttuale: Date = new Date();
  tipoFiltro: modalitàFiltro = 'giorno';
  dataInizio = '';
  dataFine = '';
colonne: Colonna[] = [
  { colonna: 'data', nomeColonna: 'Data' },
  { colonna: 'ora', nomeColonna: 'Ora'},
  { colonna: 'tipo', nomeColonna: 'Tipo'}
];

  ngOnInit(): void {
    this.intervalloOrologio = setInterval(() => {
    this.oraAttuale = new Date();
    this.cdr.markForCheck();
  }, 1000);
    this.timbratureService.getTimbrature().subscribe({
      next: (risposta: TimbraturaResponse[]) => {
        this.timbratureOriginali = [...risposta].reverse();
        this.filtraTimbrature();
        console.log('Timbrature recuperate', risposta);
        const oggi: string = new Date().toLocaleDateString('en-CA');
        const timbratureOggi: TimbraturaResponse[] = risposta.filter(
          (t: TimbraturaResponse) => t.data === oggi
        ); 
        if(timbratureOggi.length > 0){
          const ultimaTimbratura = timbratureOggi[timbratureOggi.length -1]; 
        this.inServizio = ultimaTimbratura.tipo === 'ENTRATA';
         } else {
          this.inServizio = false;
        }
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Errore durante il recupero delle Timbrature', err);
      }
    });
    this.authService.getUtenteAutenticato().subscribe({
      next: (utente: UtenteResponse) => {
        this.idUtente = utente.id;
      //reuperiamo le ore lavorate
      this.timbratureService.getOreGiornaliere(this.idUtente, new Date().toLocaleDateString('en-CA')).subscribe({
        next: (risposta: OreGiornaliereResponse) => {
          this.oreGiornaliere = risposta;
          this.cdr.markForCheck();
          console.log('Ore lavorate oggi', risposta);
        },
        error: (err) => {
          console.error('Errore durante il cacolo delle ore lavorate', err);
        } 
      });
      },
      error: (err) => {
        console.error('Errore durante recupero Utente', err);
      }
    });
    this.fraseService.getFraseDelGiorno().subscribe({
  next: (frase: FraseDelGiorno) => {
    this.fraseDelGiorno = frase;
    this.cdr.markForCheck();
  },
  error: (err) => {
    console.error('Errore durante il recupero della frase', err);
  }
});
  }

  timbra(): void {
      const dati: TimbraturaRequest = {
        tipo: this.inServizio ? 'USCITA' : 'ENTRATA'
      };
        
    this.timbratureService.timbra(dati).subscribe({
      next: (risposta: string) => {
        console.log("Timbratura effetuata", risposta);
        this.inServizio = !this.inServizio;
        this.cdr.markForCheck();
        this.timbratureService.getTimbrature().subscribe({
          next: (risposta: TimbraturaResponse[]) => {
            this.timbratureOriginali = [...risposta].reverse();
            this.filtraTimbrature();
            this.cdr.markForCheck();
          }
        })
      },
      error: (err: HttpErrorResponse) => {
        console.error("Errore durante l'aggiornamento delle Timbrature", err);
      }
    });
  }

  filtraTimbrature(): void {
    if(this.tipoFiltro === 'giorno'){
      this.timbrature = this.timbratureOriginali.filter(
        t => t.data === this.dataSelezionata);
    } else {
      if(!this.dataInizio || !this.dataFine || this.dataInizio > this.dataFine){
        this.timbrature = [];
        return;
      }
      this.timbrature = this.timbratureOriginali.filter(
        t => t.data >= this.dataInizio && t.data <= this.dataFine
      );
    }
  }
  cambiaModalita(modalita: modalitàFiltro): void {

    this.tipoFiltro = modalita;
    if(modalita === 'giorno'){
      this.dataInizio = '';
      this.dataFine = '';
      this.dataSelezionata = new Date().toLocaleDateString('en-CA');
    } else {
      this.dataSelezionata = new Date().toLocaleDateString('en-CA');
    }
    this.filtraTimbrature();
  }

ngOnDestroy(): void {
  if(this.intervalloOrologio){
    clearInterval(this.intervalloOrologio);
  }
}

}
