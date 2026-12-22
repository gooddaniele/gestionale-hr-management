import {
  Injectable,
  ApplicationRef,
  EnvironmentInjector,
  createComponent,
} from '@angular/core';
import { GenericDialog } from '../shared/generic-dialog/generic-dialog';
//rendere disponibile il servizio in tutta l'app
@Injectable({
  providedIn: 'root',
})
export class DialogService {
  constructor(
    private riferimentoApp: ApplicationRef, //riferimento all'applicazione ng
    private iniettore: EnvironmentInjector, //recupero delle dipendenze del componente
  ) {}
  //promise perché bisogna gestire una richiesta asincrona, promise può gestire un solo valore
  toOpen(titolo: string, messaggio: string, conferma?:string, modo?: 'visualizza'): Promise<boolean> {
    //resolve è una funzione che permette di risolvere la promise restituendo un valore
    return new Promise((resolve) => {
      //creazione dinamica del componente, non serve inserirlo nel template
      let riferimentoComponente = createComponent(GenericDialog, {
        environmentInjector: this.iniettore, //iniettore per risolvere le dipendenze del componente
      });
      //passaggio dei dati all'istanza
      riferimentoComponente.setInput('titolo', titolo);
      riferimentoComponente.setInput('messaggio', messaggio);
      if(conferma){
      riferimentoComponente.setInput('conferma', conferma);
      }
      if(modo){
      riferimentoComponente.setInput('modo', modo);
      }
      riferimentoComponente.setInput('mostra', true);
      //collega il componente all'app ng, la view contiene le informazioni per gestire rendering e component
      this.riferimentoApp.attachView(riferimentoComponente.hostView);
      //oggetto js che rappresenta un documento html, document.body -> tag del body;
      //AppendChild()-> metodo di js permette di inserire un elemento html in un altro elemento
      //(...)-> restituisce l'elemento DOM che contiene il componente NG, inserisce nel DOM(la rappresentazione di elementi html)
      document.body.appendChild(riferimentoComponente.location.nativeElement);
      let chiusa = false;
      
      const chiudi = (event: boolean) => {
        if (chiusa) return;
        //     // //stacchiamo la view da ng che non la deve più gestire
        this.riferimentoApp.detachView(riferimentoComponente.hostView);
        //     // //distrugge l'istanza del componente
        riferimentoComponente.destroy();
        //     // //rimuove l'elemento dal dom
        riferimentoComponente.location.nativeElement.remove();
        resolve(event);
      };
      riferimentoComponente.instance.confermazione.subscribe(() => {
        chiudi(true);
      });
      riferimentoComponente.instance.annullamento.subscribe(() => {
        chiudi(false);
      });
    });
  }

  //   close(event: boolean) {
  //     // //stacchiamo la view da ng che non la deve più gestire
  //this.riferimentoApp.detachView(this.riferimentoComponente.hostView);
  //     // //distrugge l'istanza del componente
  //     // this.riferimentoComponente.destroy();
  //     // //rimuove l'elemento dal dom
  //     // this.riferimentoComponente.location.nativeElement.remove();
  //     this.resolve(event);
  //   }
}
