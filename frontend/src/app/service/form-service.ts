import { Injectable, inject, ApplicationRef, createComponent, EnvironmentInjector } from '@angular/core';
import { GenericForm } from '../shared/generic-form/generic-form';
import { ModificaUtente } from '../models/modifica-utente';
@Injectable({
    providedIn: 'root',
})
export class FormService {
    riferimentoApp = inject(ApplicationRef);
    iniettore = inject(EnvironmentInjector);

    toOpen(id: number, nome: string, cognome: string, email: string): Promise<ModificaUtente | null> {
    return new Promise((resolve)=> {
        let riferimentoForm = createComponent(GenericForm, {
           environmentInjector: this.iniettore, 
        })
        riferimentoForm.setInput('id', id); 
        riferimentoForm.setInput('nome', nome);
        riferimentoForm.setInput('cognome', cognome); 
        riferimentoForm.setInput('email', email); 
        this.riferimentoApp.attachView(riferimentoForm.hostView);
        document.body.appendChild(riferimentoForm.location.nativeElement);
        let chiusa = false; 
        const chiudi=(dati : ModificaUtente | null):void=> {
          if(chiusa) return; 
          this.riferimentoApp.detachView(riferimentoForm.hostView);
          riferimentoForm.location.nativeElement.remove();
          riferimentoForm.destroy(); 
          chiusa = true;   
          resolve(dati);
        }
        riferimentoForm.instance.modifica.subscribe((dati)=> chiudi(dati))
        riferimentoForm.instance.annulla.subscribe(()=> chiudi(null))
    })  
    
    }

}
