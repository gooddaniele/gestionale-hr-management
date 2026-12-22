import { Routes } from '@angular/router';
import { Login } from './login/login';
import { Dashboard } from './dashboard/dashboard';
import { Registrazione } from './registrazione/registrazione';
import { authGuard } from './auth.guard';
import { Sidenav } from './sidenav/sidenav';
import { Dipendenti } from './dipendenti/dipendenti';
import { Presenze } from './presenze/presenze';
import { Profilo } from './profilo/profilo';
import { FerieComponent } from './ferie-component/ferie-component';


export const routes: Routes = [

    {
        path:'',
        component:Login,
        pathMatch: 'full'
    },
    {
        path: 'registrazione',
        component:Registrazione
    },
    {
        path:'',
        component:Sidenav,
        canActivate:[authGuard],
        children: [
            {
                path: 'dashboard',
                component:Dashboard
            },
            {
                path: 'dipendenti',
                component:Dipendenti

            },
            {
                path: 'presenze',
                component:Presenze
            },
            {
                path: 'profilo',
                component:Profilo
            }, 
            {
                path: 'ferie',
                component: FerieComponent
            }
            
        ]
    }
];
