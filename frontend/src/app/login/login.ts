import { Component, inject } from '@angular/core';
import { ReactiveFormsModule, FormGroup, FormControl, Validators } from '@angular/forms';
import { AuthService } from '../service/auth.service';
import { Router } from '@angular/router';
import { RouterLink } from '@angular/router';
import { LoginRequest } from '../models/login-requests';
import { TokenResponse } from '../models/TokenResponse';


@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {

private authService = inject(AuthService);  
private router = inject(Router);



//form group valore iniziale, validator, metodo per validare il campo, nel campo email metodo se l'email esiste già
  mostraPassword: boolean = false;
  messaggioRecupero: string = '';
  
  togglePassword(): void {
    this.mostraPassword = !this.mostraPassword;
  }

  loginForm = new FormGroup({
    email: new FormControl('admin@test.com', {
      nonNullable: true,
      validators: [
      Validators.required,
      Validators.email
    ]}),

    password: new FormControl('adminTest', {
      nonNullable: true,
      validators: [
      Validators.required
    ]})
  });

  accedi(): void {
    if(this.loginForm.valid) {
      const dati: LoginRequest = this.loginForm.getRawValue();
     this.authService.login(dati).subscribe({
      next: (risposta: TokenResponse) => {
       localStorage.setItem('token', risposta.token);
        console.log('Login riuscito', risposta);
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        console.error('Login non riuscito!', err);
      }
     });
     // console.log("Email", dati.email);
     // console.log("Password", dati.password)
    } else {
      console.log('Form non valido!');
    }
  }
}
