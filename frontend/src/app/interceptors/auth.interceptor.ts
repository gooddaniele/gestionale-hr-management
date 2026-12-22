import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  // Recuperiamo il token dal localStorage
  const token = localStorage.getItem('token');

  // Se non esiste, lasciamo passare la richiesta originale
  if (!token) {
    return next(req);
  }

  // Creiamo una copia della richiesta aggiungendo il token
  const richiestaConToken = req.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  });

  return next(richiestaConToken);
};