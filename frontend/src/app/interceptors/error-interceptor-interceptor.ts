import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { Errore } from '../models/errore';
import { ToastService } from '../service/toast-service';
export const errorInterceptorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const toastService = inject(ToastService);
  //401, 403, user not found
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const erroreBackend = error.error as Errore;
      
      switch (error.status) {
        case 404: {
          toastService.toOpen(erroreBackend.error, erroreBackend.message);
          break;
        }
        case 403: {
          toastService.toOpen('utente non autorizzato', 'permesso per accedere alla sezione mancante');
          router.navigate(['/dashboard']);
          break;
        }
        case 401: {
          toastService.toOpen('Sessione scaduta', 'La sessione è scauta. Effettua nuovamente il login');
          localStorage.removeItem('utente');
          localStorage.removeItem('token');
          router.navigate(['/']);
          break;
        }
        default: {
          toastService.toOpen('Errore imprevisto', 'Si è causato un errore durante la comunicazione con il server. Ci scusiamo per il disagio');
          break;
        }
      }
      return throwError(() => error);
    }),
  );
};
