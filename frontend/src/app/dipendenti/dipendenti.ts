import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { UtenteResponse } from '../models/utente-response';

//Tipo personalizzato fuori classe e per schede
import { UtenteService } from '../service/utente.service';
import { ModificaRuolo } from '../models/modifica-ruolo';
import { RuoloRisposta } from '../models/ruolo-risposta';
import { GenericTable } from '../shared/generic-table/generic-table';
import { FormsModule, ReactiveFormsModule, FormGroup, FormControl, Validators } from '@angular/forms';
import { DialogService } from '../service/dialog-service';
import { Colonna } from '../models/colonna';
import { GenericRicerca } from '../shared/generic-ricerca/generic-ricerca';
import { RuoloService } from '../service/ruolo-service';
import { RicercaGenerica } from '../models/ricerca-generica';
import { ModificaUtente } from '../models/modifica-utente';
import { ToastService } from '../service/toast-service';
import { FormService } from '../service/form-service';
import { email } from '@angular/forms/signals';
import { TimbratureService } from '../service/timbrature.service';
import { PresenzaGiornalieraResponse } from '../models/PresenzeGiornaliereResponse';
import { DettagliUtenteService } from '../service/dettagli-utente-service';
import { DettagliUtenteResponse } from '../models/dettagliUtenteResponse';
//Tipo personalizzato fuori classe
type TabDipendenti = 'dipendenti' | 'presenti' | 'ferie' | 'malattia';

@Component({
  imports: [FormsModule, ReactiveFormsModule, GenericTable, GenericRicerca],
  selector: 'app-dipendenti',
  styleUrl: './dipendenti.css',
  templateUrl: './dipendenti.html',
  standalone: true,
})
export class Dipendenti implements OnInit {
  private cdr = inject(ChangeDetectorRef);
  private UtenteService = inject(UtenteService);
  private RuoloService = inject(RuoloService);
  private dialogService = inject(DialogService);
  private toastService = inject(ToastService); 
  private formService= inject(FormService);
  private timbratureService = inject(TimbratureService);
  private dettagliUtenteService = inject(DettagliUtenteService);
  // private genericDialog = inject(GenericDialog);
  //Elenco completo della Lista ricevuta dal Backend
  dipendenti: UtenteResponse[] = [];
  //elenco dipendenti presenti in giornata
  presenti: PresenzaGiornalieraResponse[] = [];
  // Dipendente selezionato per l'invio delle notifiche
  dipendenteNotificaSelezionato: PresenzaGiornalieraResponse | null = null;
  //Gestione caricamento errori
  caricamento = true;
  messaggioErrore = '';
  //Gestione ricerca
  ricercaDipendenti: RicercaGenerica = {
    label: 'cerca un dipendente',
    placeholder: 'inserisci qui nome e cognome',
    ricerca: '',
  };
 ricercaPresenti: RicercaGenerica = {
  label: 'cerca un dipendente presente',
  placeholder: 'inserisci nome o cognome',
  ricerca: ''
};
  //Elenco filtrato della lista ricevuto dal backend
  dipendentiFiltrati: UtenteResponse[] = [];
  dipendentiFerie: UtenteResponse[] =[];
  //Proprietò dichiarata che serve per conservare i dettagli e dati del dipentende che abbiamo selezionato
  dipendenteSelezionato: UtenteResponse | null = null;
  dipendenteDaModificare: ModificaUtente | null = null;
  //ricerca per ruoli
  ruoloSelezionato = 'tutti';
  //ruoli mostrati dinamicamente
  ruoli: RuoloRisposta[] = [];
  //dati per la generazione della tabella, prime ng libreria per i component angular
  colonne: Colonna[] = [
    { colonna: 'id', nomeColonna: 'id' },
    { colonna: 'nome', nomeColonna: 'nome' },
    { colonna: 'cognome', nomeColonna: 'cognome' },
    { colonna: 'email', nomeColonna: 'email' },
    { colonna: 'attivo', nomeColonna: 'stato' },
    { colonna: 'ruoloId', nomeColonna: 'ruolo' },
  ];
  colonneFerie: Colonna[] =[
   {colonna: 'nome', nomeColonna: 'nome'},
   {colonna: 'cognome', nomeColonna: 'cognome'},
   {colonna: 'email', nomeColonna: 'email'},
   {colonna: 'giorniFerie', nomeColonna: 'giorni di ferie'}

  ];
  //Proprietà che va dichiarata dentro classe e scheda iniziale
  tabAttiva: TabDipendenti = 'dipendenti';

  ngOnInit(): void {
    this.UtenteService.getDipendenti().subscribe({
      next: (risposta: UtenteResponse[]) => {
        this.dipendenti = risposta;
        this.dipendentiFiltrati = risposta;

        this.caricamento = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Errore caricamento chiamata Dipendenti', err);
        this.messaggioErrore = 'Impossibile caricare Dipendenti!';
        this.caricamento = false;
        this.cdr.markForCheck();
      },
    });
    this.RuoloService.getTuttiRuoli().subscribe({
      next: (risposta: RuoloRisposta[]) => {
        console.log('ruoli ricevuti: ', risposta);
        this.ruoli = risposta;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Errore caricamento chiamata ruoli', err);
        this.messaggioErrore = 'Impossibile caricare ruoli!';
        this.caricamento = false;
        this.cdr.markForCheck();
      },
    });
    this.caricaPresenti();
    this.cdr.markForCheck();
  }
  //Metodo per filtrare la ricerca dei dipendenti
  cercaDipendenti(dipendente: string): void {
    const nomeCognome = dipendente.trim().split(' ');
    const nome = nomeCognome[0];
    const cognome = nomeCognome[1];
    this.dipendentiFiltrati = this.dipendenti.filter(
      (d) => d.nome.toLowerCase().includes(nome) 
      || d.cognome.toLowerCase().includes(cognome) 
      || d.cognome.toLocaleLowerCase().includes(nome), 
    );
    this.cdr.markForCheck();
  }
  //ricerca tramite select, seleziona tutti i dipendenti con un determinato ruolo
  cercaByRuolo(): void {
    if (this.ruoloSelezionato === 'tutti') {
      this.dipendentiFiltrati = this.dipendenti;
    } else {
      this.dipendentiFiltrati = this.dipendenti.filter(
        (d) => d.ruoloId.toString() === this.ruoloSelezionato,
      );
    }
  }

  //Metodo per cambiare scheda
  //bottone modifica attività stato DD: meglio così (frontend decide ed invia lo stato) o far invertire lo stato al backend?
  async modificaStato(dipendente: UtenteResponse) {
    console.log('pulsante cliccato', dipendente);
    await this.dialogService
      .toOpen(
        `conferma modifica stato`,
        `sei sicuro di voler modificare lo stato di ${dipendente.nome} ${dipendente.cognome}?`, 'conferma la modifica'
      )
      .then((result) => {
        console.log(result);
        // this.dialogService.close();
        if (result) {
          this.UtenteService.patchStatoDipendente(dipendente.id, !dipendente.attivo).subscribe({
            next: (risposta: boolean) => {
              console.log('risposta arrivata: ', risposta);
              dipendente.attivo = risposta;
              this.cdr.markForCheck();
              console.log('stato modificato: ', risposta);
            },
            error: (err) => {
              console.error('errore: ', err);
            },
          });
        }
      })
      .catch((error) => {
        console.error(error);
      });
  }

  async modificaRuolo(dipendente: UtenteResponse, nuovoRuoloId: number) {
    
    console.log('pulsante cliccato', dipendente);

    const confermato = await this.dialogService.toOpen(
      `conferma modifica ruolo`,
      `sei sicuro di voler cambiare il ruolo di ${dipendente.nome} ${dipendente.cognome}?`, 'conferma la modifica'
    );
    this.dipendenteSelezionato = dipendente;
    if (confermato) {
      const nuovoRuolo: ModificaRuolo = {
        id: nuovoRuoloId,
      };
      this.RuoloService.patchRuolo(dipendente.id, nuovoRuolo).subscribe({
        next: (risposta: ModificaRuolo) => {
          console.log('risposta arrivata: ', risposta);
          dipendente.ruoloId = risposta.id;
          this.cdr.markForCheck();
          console.log('stato modificato: ', risposta);
        },
        error: (err) => {
          console.error('errore: ', err);
        },
      });
    }
  }

  selezionaTab(tab: TabDipendenti): void {
    this.tabAttiva = tab;

    if (tab === 'dipendenti') {
      this.ricercaDipendenti.ricerca = '';
      this.ruoloSelezionato = 'tutti';
      this.dipendentiFiltrati = this.dipendenti;
      this.cdr.markForCheck();
    } else if(tab === 'ferie'){
      this.mostraDipendentiInFerie();
    }
  }
  async modificaDettaglio(utente: ModificaUtente): Promise<void>{
    const dati= await this.formService.toOpen(utente.id, utente.nome, utente.cognome, utente.email)
    if(dati=== null) return; 
    const utenteModificato: ModificaUtente= {
      id: utente.id,
      nome: dati.nome,
      cognome:dati.cognome,
      email:dati.email
    }
    
    this.UtenteService.patchNomeCognomeEmail(utenteModificato).subscribe({
      next: (risposta: string) => {
        this.toastService.toOpen('successo!', risposta);
        this.dipendenti= this.dipendenti.map(d => d.id === utenteModificato.id?{
          ...d,
          nome: utenteModificato.nome,
          cognome: utenteModificato.cognome,
          email: utenteModificato.email,
        }: d);
        this.dipendentiFiltrati= this.dipendentiFiltrati.map(d=> d.id === utenteModificato.id?{
          ...d,
          nome: utenteModificato.nome,
          cognome: utenteModificato.cognome,
          email: utenteModificato.email,
        }:d);
        this.cdr.markForCheck();
             },
    error: (err) => {
  console.log("Status:", err.status);
  console.log("Errore backend:", err.error);
  console.log("Messaggio:", err.error?.message);
  }})
  }
  apriDettaglio(id: number): void{
    this.UtenteService.getDipendente(id).subscribe({
      next: (risposta: UtenteResponse) => { 
        let u: ModificaUtente = {
          id: risposta.id,
          nome: risposta.nome,
          cognome: risposta.cognome,
          email:risposta.email
        }
        this.modificaDettaglio(u);
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Errore caricamento Dettagli dipendente', err);
      },
    });
  }
  chiudiDettaglio(): void {
    this.dipendenteSelezionato = null;
    this.cdr.markForCheck();
  }
  mostraDipendentiInFerie(): void {
    this.dettagliUtenteService.getDipendentiInFerie().subscribe({
      next:(risposta: UtenteResponse[]) => {
        console.log('Dipendenti in ferie:', risposta);
      console.log('Numero dipendenti:', risposta.length);
        this.dipendentiFerie = risposta; 
        this.caricamento = false;
        this.cdr.markForCheck();
      }, error: (errore) => {
      console.error('Errore recupero dipendenti in ferie:', errore);
      this.caricamento = false;
      this.cdr.markForCheck();
  }
})
  }
  
      apriDettaglioFerie(id: number): void{
      this.dettagliUtenteService.getDettagliUtente(id).subscribe({
        next:(risposta:DettagliUtenteResponse)=> {
        this.toastService.toOpen('ruolo svolto in azienda: '+risposta.ruoloAziendale, 'giorni di ferie rimanenti: '+risposta.giorniFerieRimanenti.toString());
        this.cdr.markForCheck();  
        }
      })
      }
}

   //metodo per recuperare i dipendenti presenti in giornata
   caricaPresenti(): void {
    this.timbratureService.getPresenti().subscribe({
      next: (risposta: PresenzaGiornalieraResponse[]) => {
        this.presenti = risposta;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Errore recupero lista presenti', err);
      }
    });
   }
   // Recupera il nome del ruolo partendo dal suo ID
  nomeRuolo(idUtente: number): string {
  const dipentende = this.dipendenti.find(d => d.id === idUtente);
  if(dipentende){
  const ruolo = this.ruoli.find(r => r.id === dipentende.ruoloId);
  return ruolo ? ruolo.nome : 'Non disponibile';
  }
  return 'Non disponibile';
}
// Seleziona o deseleziona il dipendente destinatario
selezionaDipendenteNotifica(dipendente: PresenzaGiornalieraResponse): void {
  if (this.dipendenteNotificaSelezionato?.idUtente === dipendente.idUtente) {
    this.dipendenteNotificaSelezionato = null;
  } else {
    this.dipendenteNotificaSelezionato = dipendente;
  }
}
// Formulario per la creazione di una notifica
formNotifica = new FormGroup({

  titolo: new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(80)]
  }),

  messaggio: new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(500)]
  })
});

inviaNotifica(): void {

  // Controlliamo che il modulo sia valido
  if (this.formNotifica.invalid || !this.dipendenteNotificaSelezionato) {
    this.formNotifica.markAllAsTouched();
    return;
  }

  // Recuperiamo i dati inseriti
  const notifica = this.formNotifica.getRawValue();

  // Simuliamo l'invio della notifica
  console.log('Notifica temporanea:', {
    destinatario: this.dipendenteNotificaSelezionato,
    titolo: notifica.titolo,
    messaggio: notifica.messaggio
  });

  // Conferma temporanea
  this.toastService.toOpen(
    'Notifica pronta!',
    'La notifica è stata preparata correttamente.'
  );
  // Puliamo il modulo
  this.formNotifica.reset();
  // Deselezioniamo il dipendente
  this.dipendenteNotificaSelezionato = null;
  this.cdr.markForCheck();
}
cercaPresenti(testo: string): void {
  this.ricercaPresenti.ricerca = testo;
}
get presentiFiltrati(): PresenzaGiornalieraResponse[] {
  const ricerca = this.ricercaPresenti.ricerca.trim().toLowerCase();

  if (!ricerca) {
    return this.presenti;
  }

  return this.presenti.filter(dipendente => {
    const nome = dipendente.nome.toLowerCase();
    const cognome = dipendente.cognome.toLowerCase();
    const nominativo = `${nome} ${cognome}`;
    const nominativoInvertito = `${cognome} ${nome}`;

    return nominativo.includes(ricerca) ||
           nominativoInvertito.includes(ricerca);
  });
}
}