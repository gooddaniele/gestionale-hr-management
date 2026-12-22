import { Component, Input } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-generic-card',
  styleUrl: './generic-card.css',
  templateUrl: './generic-card.html',
})

export class GenericCard {

@Input() titolo: string = '';
@Input() sottotitolo: string = '';
// @Input() oreLavorate: number = 0;
// @Input() stato: string = 'Non in servizio';
// @Input() orarioEntrata: string = '--:--';
// @Input() orarioUscita: string = '--:--';

}
