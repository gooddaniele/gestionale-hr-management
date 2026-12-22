import { Component, EventEmitter, Input, Output, TemplateRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Colonna } from '../../models/colonna';
import { ModificaUtente } from '../../models/modifica-utente';
@Component({
  imports: [CommonModule],
  standalone: true,
  selector: 'app-generic-table',
  styleUrl: './generic-table.css',
  templateUrl: './generic-table.html',
})
export class GenericTable {
  @Input() colonne: Colonna[]=[];
  @Input() elenco: any[]=[]; 
  @Input() modelli?: { [key:string]: TemplateRef<any> };
  @Input() caricamento = false; 
  @Input() messaggioErrore = '';
  @Input() messaggioVuoto = 'dato non presente';
  @Input() elementoSelezionato: any = null;
  @Output() rigaSelezionata = new EventEmitter<any>(); 

  rigaCliccata(riga: any){
    this.rigaSelezionata.emit(riga); 
  }
}
