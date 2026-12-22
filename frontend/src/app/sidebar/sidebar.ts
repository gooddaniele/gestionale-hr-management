import { Component, OnInit } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-sidebar',
  styleUrl: './sidebar.css',
  templateUrl: './sidebar.html',
})
export class Sidebar implements OnInit {
 
public visualizzaDipendenti = false;

ngOnInit(): void {
  const token = localStorage.getItem('token');

  if (!token) {
    this.visualizzaDipendenti = false;
    return;
  }

  try {
    // Dividiamo il JWT e recuperiamo il payload
    const payload = token.split('.')[1];

    // Decodifichiamo il payload
    const datiUtente = JSON.parse(
      atob(payload.replace(/-/g, '+').replace(/_/g, '/'))
    );

    // Recuperiamo il ruolo dal token
    const ruoloId = Number(datiUtente.ruoloId);

    this.visualizzaDipendenti = ruoloId === 1 || ruoloId === 2;

    console.log('Ruolo ID:', ruoloId);

  } catch (errore) {
    console.error('Errore durante la lettura del JWT:', errore);
    this.visualizzaDipendenti = false;
  }
}
  
}
