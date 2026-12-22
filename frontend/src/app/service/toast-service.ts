import { Injectable, ApplicationRef, EnvironmentInjector, createComponent, inject } from '@angular/core';
import { GenericToast } from '../shared/generic-toast/generic-toast';
import { ModificaUtente } from '../models/modifica-utente';
@Injectable({
    providedIn: 'root',
})
export class ToastService {
riferimentoApp = inject(ApplicationRef); 
iniettore = inject(EnvironmentInjector);

toOpen(titolo: string, messaggio: string): Promise<void> {
    return new Promise((resolve)=> {
        let riferimentoToast = createComponent(GenericToast, {
            environmentInjector: this.iniettore,
        })
        riferimentoToast.setInput('titolo', titolo),
        riferimentoToast.setInput('messaggio', messaggio),
        this.riferimentoApp.attachView(riferimentoToast.hostView),
        document.body.appendChild(riferimentoToast.location.nativeElement);
        console.log(riferimentoToast.location.nativeElement);
        let chiusa = false;
        const chiudi = ():void =>{
            if (chiusa) return; 
            this.riferimentoApp.detachView(riferimentoToast.hostView);
            riferimentoToast.location.nativeElement.remove();
            riferimentoToast.destroy();
            chiusa = true;
            resolve();
        }
        riferimentoToast.instance.chiudi.subscribe(()=> chiudi()); 
    });
}
}
