import { Component, Input, Output, EventEmitter } from '@angular/core';
import { RicercaGenerica } from '../../models/ricerca-generica';
import { FormsModule } from '@angular/forms';

@Component({
  imports: [FormsModule],
  standalone: true,
  selector: 'app-generic-ricerca',
  styleUrl: './generic-ricerca.css',
  templateUrl: './generic-ricerca.html',
})
export class GenericRicerca {
  @Input() dati: RicercaGenerica= {
    label: '', placeholder:'', ricerca: '',
  }; 
  @Output() risultato = new EventEmitter<string>();
}
