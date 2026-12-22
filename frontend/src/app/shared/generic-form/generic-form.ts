import { Component, Input, Output, EventEmitter, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ModificaUtente } from '../../models/modifica-utente';
@Component({
  imports: [CommonModule, FormsModule],
  selector: 'app-generic-form',
  styleUrl: './generic-form.css',
  templateUrl: './generic-form.html',
})

export class GenericForm implements OnChanges {
private valoriIniziali = {
  nome: '',
  cognome: '',
  email: ''
};

@Input() id: number= 0;   
@Input() nome: string= ''; 
@Input() cognome: string= '';
@Input() email: string= ''; 
@Input() modalita: 'modale' | 'inline' = 'modale';
@Output() modifica = new EventEmitter<ModificaUtente>();
@Output() annulla = new EventEmitter<void>();
invioModifica(){
  const dati: ModificaUtente= {
    id: this.id,
    nome: this.nome,
    cognome: this.cognome,
    email: this.email,
  } 
  this.modifica.emit(dati);
}
invioAnnulla(){
  this.nome = this.valoriIniziali.nome;
  this.cognome = this.valoriIniziali.cognome;
  this.email = this.valoriIniziali.email;

  this.annulla.emit();
}
ngOnChanges(changes: SimpleChanges): void {
   this.valoriIniziali = {
    nome: this.nome,
    cognome: this.cognome,
    email: this.email
  };
}

}
