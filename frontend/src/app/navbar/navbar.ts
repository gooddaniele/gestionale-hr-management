import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { AuthService } from '../service/auth.service';
import { Router } from '@angular/router';
import { UtenteResponse } from '../models/utente-response';
import { DettagliUtenteService } from '../service/dettagli-utente-service';
import { FotoProfiloResponse } from '../models/FotoProfiloResponse';

@Component({
  imports: [],
  selector: 'app-navbar',
  styleUrl: './navbar.css',
  templateUrl: './navbar.html',
})
export class Navbar implements OnInit {

private authService = inject(AuthService);
private router = inject(Router);
private cdr = inject(ChangeDetectorRef);
private dettagliUtente = inject(DettagliUtenteService);

fotoProfilo: string | null = null;
utente: UtenteResponse | null = null;
mostraNotifiche: boolean = false;
mostraProfilo: boolean = false;
numeroNotificheNonLette: number = 1;
ruoloId: number | null = null;


ngOnInit(): void {
  this.authService.getUtenteAutenticato().subscribe({
    next: (utente) => {
      this.utente = utente;
      this.cdr.markForCheck();
      console.log('Utente autenticato:', utente);
    },
    error: (errore) => {
      console.error('Errore recupero utente:', errore);
    }
  });
this.dettagliUtente.getMiaFoto().subscribe({
  next: (risposta: FotoProfiloResponse) => {
    this.fotoProfilo = risposta.fotoProfilo
      ? `data:image/jpeg;base64,${risposta.fotoProfilo}`
      : null;

    this.cdr.markForCheck();
  },
  error: (err) => {
    console.error('Errore recupero foto profilo:', err);
  }
});

}

toggleNotifiche(): void {
  this.mostraNotifiche = !this.mostraNotifiche;
  this.mostraProfilo = false;
}

toggleProfilo(): void {
  this.mostraProfilo = !this.mostraProfilo;
  this.mostraNotifiche = false;
}

apriProfilo(): void {
  this.mostraProfilo = false;
  this.router.navigate(['/profilo']);
}

esci(): void {
  this.authService.logout();
  this.router.navigate(['/']);
}

}
