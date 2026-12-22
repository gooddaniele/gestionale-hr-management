import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-generic-toast',
  styleUrl: './generic-toast.css',
  templateUrl: './generic-toast.html',
})
export class GenericToast {
  @Input() titolo: string= '';
  @Input() messaggio: string = ''; 
  @Input() data: string= new Date().toISOString();;
  @Output() chiudi = new EventEmitter<void>();

  chiusura():void{
    this.chiudi.emit(); 
  }
  
}
