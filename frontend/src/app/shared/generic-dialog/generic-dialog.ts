import {
  Component,
  Input,
  Output,
  EventEmitter,
  ViewChild,
  ElementRef,
  OnChanges,
  AfterViewInit,
  SimpleChanges,
} from '@angular/core';

@Component({
  imports: [],
  selector: 'app-generic-dialog',
  styleUrl: './generic-dialog.css',
  templateUrl: './generic-dialog.html',
  standalone: true,
})
export class GenericDialog implements OnChanges, AfterViewInit {
  @Input() titolo: string = 'Conferma operazione';
  @Input() messaggio: string = 'Sei sicuro di voler confermare?';
  @Input() conferma: string = 'conferma';
  @Input() annulla: string = 'annulla';
  @Input() mostra: boolean = false;
  @Input() modo: 'visualizza' | 'modifica' = 'modifica'; 
  @Output() confermazione = new EventEmitter<void>();
  @Output() annullamento = new EventEmitter<void>();
  

  @ViewChild('dialogHtml') miaDialog!: ElementRef<HTMLDialogElement>;

  invioConferma(): void {
    //this.close();
    this.confermazione.emit();
  }
  invioAnnulla(): void {
    this.annullamento.emit();
  }
  aggiornaDialog(): void {
    if (!this.miaDialog) {
      return;
    }
    if (this.mostra && !this.miaDialog.nativeElement.open) {
      this.open()
    }
    if (!this.mostra && this.miaDialog.nativeElement.open) {
      this.close(); 
    }
  }
  ngAfterViewInit(): void {
    this.aggiornaDialog();
  }
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['mostra']) this.aggiornaDialog();
  }

  open(){
    this.miaDialog.nativeElement.showModal();
  }

  close(){
    this.miaDialog.nativeElement.close();
  }
}
