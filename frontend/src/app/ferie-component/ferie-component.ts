import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { GenericTable } from '../shared/generic-table/generic-table';
import { Ferie } from '../models/ferie';
import { FerieService } from '../service/ferie-service';
import { Colonna } from '../models/colonna';
import { ApprovazioneFerie } from '../models/approvazione-ferie';
import { UtenteService } from '../service/utente.service';
import { ToastService } from '../service/toast-service';
import { DettagliUtenteService } from '../service/dettagli-utente-service';
import { DettagliUtenteResponse } from '../models/dettagliUtenteResponse';
import { DialogService } from '../service/dialog-service';
import { FormsModule } from '@angular/forms';
@Component({
  imports: [GenericTable, FormsModule],
  selector: 'app-ferie-component',
  styleUrl: './ferie-component.css',
  templateUrl: './ferie-component.html',
})
//va collegata alla side bar
export class FerieComponent implements OnInit {
  cdr = inject(ChangeDetectorRef); 
  dialogService = inject(DialogService);
  ferieService = inject(FerieService);
  toastService = inject(ToastService);
  utenteService = inject(UtenteService);
  dettagliUtenteService = inject(DettagliUtenteService); 
  ferieTutte:Ferie[]= []; 
  //apri dettaglio utente
dettagliUtente: DettagliUtenteResponse | null = null; 
  //invio modifica dello stato
  SingolaRichiestaFerie: Ferie | null = null; 
  //parametri tabella
  caricamento = true; 
  ferieFiltrate: Ferie[]= [];  
  messaggioErrore: string = "";
  colonne: Colonna[] = [
  {colonna: "nomeRichiedente", nomeColonna: "nome"}, 
  {colonna: "cognomeRichiedente", nomeColonna: "cognome"}, 
  {colonna: "giorni", nomeColonna: "giorni"}, 
  {colonna: "utenteId", nomeColonna: "id del dipendente"}, 
  {colonna:"stato", nomeColonna: "stato della richiesta"},
  ];
  ngOnInit(): void { //mettere il numero dei giorni di ferie
  this.ferieService.getTutteFerie().subscribe({
    next:(risposta : Ferie[]) => {
      this.ferieTutte = risposta; 
      this.ferieFiltrate = risposta; 
      this.caricamento = false;  
      this.cdr.markForCheck(); 
    },
    error: (err) =>{
      console.error("errore nel caricamento delle richieste di ferie", err);
      this.messaggioErrore = 'Impossibile caricare le ferie';
      this.caricamento = false; 
      this.cdr.markForCheck(); 
    }
  });
  }
  apriDettagliFerieUtente(id: number){ //mettere nel dettaglio i giorni di ferie
  this.dettagliUtenteService.getDettagliUtente(id).subscribe({
    next: (risposta: DettagliUtenteResponse) => {
    this.dialogService.toOpen("Dettagli dipendente", "ruolo aziendale svolto: " + risposta.ruoloAziendale + ", ferie rimaste: "+risposta.giorniFerieRimanenti, undefined, 'visualizza');
    }
  })
  }
  modificaStatoFerie(modificaStatoFerie: ApprovazioneFerie){
  this.ferieService.modificaStatoFerie(modificaStatoFerie).subscribe({
    next: (response : string) => {
    if(response = "richiesta di ferie già gestita"){
     this.toastService.toOpen("ATTENZIONE",response);
    } else 
     this.toastService.toOpen("successo!", response); 
     this.cdr.markForCheck();
    },
    error: (err) => {
      console.error("errore", err);
      this.toastService.toOpen("operazione fallita!", "errore nella modifica dei dati");
        this.cdr.markForCheck();
    }
  }) 

  }
}
