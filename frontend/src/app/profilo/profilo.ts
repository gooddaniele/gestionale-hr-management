import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { UtenteResponse } from '../models/utente-response';
import { inject } from '@angular/core';
import { UtenteService } from '../service/utente.service';
import { ToastService } from '../service/toast-service';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CambioPasswordRequest } from '../models/CambioPasswordRequest';
import { DettagliUtenteService } from '../service/dettagli-utente-service';
import { DettagliUtenteResponse } from '../models/dettagliUtenteResponse';
import { AuthService } from '../service/auth.service';
import { FotoProfiloResponse } from '../models/FotoProfiloResponse';



@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-profilo',
  styleUrl: './profilo.css',
  templateUrl: './profilo.html',
  standalone: true
})

export class Profilo implements OnInit {

private utenteService = inject(UtenteService);
private toastService = inject(ToastService);
private fb = inject(FormBuilder);
private dettagliUtente = inject(DettagliUtenteService);
private authService = inject(AuthService);
private cdr = inject(ChangeDetectorRef);

  utente: UtenteResponse | null = null;
  fotoProfilo: string | null = null;
  fotoBase64: string | null = null;
  mostraPasswordAttuale: boolean = false;
  mostraNuovaPassword: boolean = false;
  mostraConfermaPassword: boolean = false;
  modificaEmailAttiva: boolean = false;
  dettaglioUtente: DettagliUtenteResponse | null = null;
  passwordInviata: boolean = false;

  ngOnInit(): void {
    console.log('ngOnInit Profilo eseguito');
   this.authService.getUtenteAutenticato().subscribe({
  next: (utente) => {
    this.utente = utente;
    this.cdr.markForCheck();
    console.log('Utente autenticato:', utente);
  },
  error: (err) => {
    console.error('Errore recupero utente:', err);
  }
});

    this.dettagliUtente.getMieiDettagli().subscribe({
      next: (risposta: DettagliUtenteResponse) => {
        this.dettaglioUtente = risposta;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Errore durante recupero Dettagli Utente', err);
        this.toastService.toOpen('Errore', 'Impossibile recuperare il Dettagli lavorativi');
      }
    });    

    // Recupera la foto profilo dell'utente autenticato
this.dettagliUtente.getMiaFoto().subscribe({
  next: (risposta: FotoProfiloResponse) => {
    // Se esiste una foto, aggiunge il prefisso necessario per visualizzarla
    this.fotoProfilo = risposta.fotoProfilo
      ? `data:image/jpeg;base64,${risposta.fotoProfilo}`
      : null;

    this.cdr.markForCheck();
  },
  error: (err) => {
    console.error('Errore durante il recupero della foto profilo:', err);
  }
});

  }

formEmail = this.fb.nonNullable.group({
  email: ['', [
    Validators.required,
    Validators.email
  ]]
});

formPassword = this.fb.nonNullable.group({

  passwordAttuale: ['', Validators.required],

  nuovaPassword: ['', [
    Validators.required,
    Validators.minLength(8)
  ]],

  confermaPassword: ['', Validators.required]

});

cambiaPassword(): void {
   this.passwordInviata = true;

  if (this.formPassword.invalid || this.passwordNonCoincidono) {
    return;
  }

  // Verifichiamo il form
  if (this.formPassword.invalid || this.passwordNonCoincidono) {
    this.formPassword.markAllAsTouched();
    return;
  }

  // Recuperiamo soltanto i dati necessari al backend
  const dati: CambioPasswordRequest = {
    passwordAttuale: this.formPassword.controls.passwordAttuale.value,
    nuovaPassword: this.formPassword.controls.nuovaPassword.value
  };

  // Inviamo la richiesta al backend
  this.utenteService.cambiaPassword(dati).subscribe({

    next: (risposta: string) => {
      this.toastService.toOpen('Password aggiornata!', risposta);

      // Puliamo il form dopo il successo
      this.formPassword.reset();

      this.mostraPasswordAttuale = false;
      this.mostraNuovaPassword = false;
      this.mostraConfermaPassword = false;
    },

    error: (err) => {
      console.error('Errore durante il cambio password:', err);

      this.toastService.toOpen(
        'Errore',
        err.error?.message ?? 'Impossibile modificare la password.'
      );
    }

  });
}
resetPasswordSeChiuso(event: Event): void {

  const sezione = event.target as HTMLDetailsElement;

  if (!sezione.open) {
    this.formPassword.reset();

    this.passwordInviata = false;

    this.mostraPasswordAttuale = false;
    this.mostraNuovaPassword = false;
    this.mostraConfermaPassword = false;
  }
}

// Attiviamo la modifica dell'email
attivaModificaEmail(): void {
  if (!this.utente) return;

  this.formEmail.controls.email.setValue(this.utente.email);
  this.modificaEmailAttiva = true;
}

// Annulliamo la modifica
annullaModificaEmail(): void {
  this.formEmail.reset();
  this.modificaEmailAttiva = false;
}

// Recupera il file selezionato e lo converte in JPEG
selezionaFoto(event: Event): void {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];

  if (!file) return;

  // Controlla che il file selezionato sia un'immagine
  if (!file.type.startsWith('image/')) {
    this.toastService.toOpen('Errore', 'Seleziona un file immagine.');
    return;
  }

  // Crea un'immagine temporanea da caricare nel browser
  const immagine = new Image();
  const url = URL.createObjectURL(file);

  immagine.onload = () => {
    // Creiamo una tela sulla quale disegnare la nuova immagine
    const canvas = document.createElement('canvas');
    const contesto = canvas.getContext('2d');

    canvas.width = 256;
    canvas.height = 256;

    if (!contesto) {
      URL.revokeObjectURL(url);
      return;
    }

    // Ritaglia l'immagine al centro per ottenere un quadrato
    const lato = Math.min(immagine.width, immagine.height);
    const x = (immagine.width - lato) / 2;
    const y = (immagine.height - lato) / 2;

    // Disegna l'immagine ridimensionandola a 256x256
    contesto.drawImage(
      immagine,
      x, y, lato, lato,
      0, 0, 256, 256
    );

    // Converte il contenuto della tela in JPEG Base64
    const risultato = canvas.toDataURL('image/jpeg', 0.8);

    // Rimuove il prefisso data:image/jpeg;base64,
    this.fotoBase64 = risultato.split(',')[1];

    // Mantiene il prefisso per visualizzare l'anteprima
    this.fotoProfilo = risultato;
    this.salvaFotoProfilo();
    this.cdr.markForCheck();

    // Libera l'URL temporaneo
    URL.revokeObjectURL(url);
  };

  immagine.onerror = () => {
    URL.revokeObjectURL(url);
    this.toastService.toOpen('Errore', 'Impossibile leggere l’immagine.');
  };

  immagine.src = url;
}

salvaFotoProfilo(): void {

  // Verifica che sia stata selezionata una foto
  if (!this.fotoBase64) return;

  this.dettagliUtente.salvaMiaFoto(this.fotoBase64).subscribe({
    next: () => {
      this.toastService.toOpen(
        'Foto aggiornata!',
        'La tua foto profilo è stata salvata correttamente.'
      );
    },
    error: (err) => {
      console.error('Errore durante il salvataggio della foto:', err);

      this.toastService.toOpen(
        'Errore',
        err.error?.message ?? 'Impossibile salvare la foto profilo.'
      );
    }
  });
}

get passwordNonCoincidono(): boolean {

  const nuova = this.formPassword.controls.nuovaPassword.value;
  const conferma = this.formPassword.controls.confermaPassword.value;

  return conferma.length > 0 && nuova !== conferma;
}

}