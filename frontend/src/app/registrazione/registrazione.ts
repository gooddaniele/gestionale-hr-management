import { AfterViewInit, Component, ElementRef, inject, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule, FormGroup, AbstractControl } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../service/auth.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { UtenteResponse } from '../models/utente-response';

@Component({
  imports: [ReactiveFormsModule, RouterLink, CommonModule],
  selector: 'app-registrazione',
  styleUrl: './registrazione.css',
  templateUrl: './registrazione.html',
})
export class Registrazione implements OnInit, AfterViewInit{

  registrazioneForm!: FormGroup;
  mostraPassword: boolean = false;
  mostraConfermaPassword: boolean = false;

  @ViewChild("errorEmail") errorEmail!: ElementRef<HTMLElement>;
  @ViewChild("emailInput") emailInput!: ElementRef<HTMLElement>;
  @ViewChild("errorPassword") errorPassword!: ElementRef<HTMLElement>;

  private authService = inject(AuthService);
  private router = inject(Router);
  private fb = inject(FormBuilder);

  constructor(){
   this.registrazioneForm = this.fb.group({
     nome:['', Validators.required],
     cognome: ['', Validators.required],
     email: ['', [Validators.required, Validators.email, this.checkEmail]],
     password: ['', [Validators.required, Validators.minLength(8)]],
     confermaPassword: ['', Validators.required]},
     { validators: this.checkPassword
  });
}

  checkEmail = (control: AbstractControl) => {
    if(control.value.length >= 3){
      this.errorEmail.nativeElement.textContent = "";
      this.emailInput.nativeElement.style.borderColor = '';
    }
  };

  checkPassword = (control: AbstractControl) => {
    const password = control.get('password')?.value;
    const confermaPassword = control.get('confermaPassword')?.value; 
    if(password && confermaPassword && confermaPassword.length >= password.length && password !== confermaPassword){
      return { passwordMismatch: true};
    }
    return null;
  }

  ngOnInit(): void {
    // console.log(this.errorEmail.nativeElement);
  }

  togglePassword(): void {
    this.mostraPassword = !this.mostraPassword;
  }

  toggleConfermaPassword(): void {
    this.mostraConfermaPassword = !this.mostraConfermaPassword;
  }

  registrati(): void {
    if(this.registrazioneForm.invalid){
      return;
    }
    const dati = this.registrazioneForm.value;
    const nuovoUtente = {
      nome: dati.nome,
      cognome: dati.cognome,
      email: dati.email,
      password: dati.password
    };
    this.authService.registrazione(nuovoUtente).subscribe({
      next: (risposta: UtenteResponse) => {
        console.log('Registrazione riuscita', risposta);
        alert('Registrazione completa: adesso puoi accedere!');
        this.router.navigate(['/']);
      },
      error: (errore: any) => {
        console.log(this.errorEmail);
        console.error('Registrazione non riuscita', errore);
        this.errorEmail.nativeElement.textContent = errore.error.message;
        this.emailInput.nativeElement.style.borderColor = 'red';
        this.emailInput.nativeElement.focus();
      }
    });
  }


  ngAfterViewInit(): void {
    console.log(this.emailInput.nativeElement);
  }


}
