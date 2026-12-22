package inbisStage.gestionale.config;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import inbisStage.gestionale.eccezioni.UserNotFoundException;
import inbisStage.gestionale.model.DettagliUtente;
import inbisStage.gestionale.model.Permesso;
import inbisStage.gestionale.model.RichiestaFerie;
import inbisStage.gestionale.model.Ruolo;
import inbisStage.gestionale.model.StatoFerie;
import inbisStage.gestionale.repository.DettagliUtenteRepository;
import inbisStage.gestionale.repository.PermessoRepository;
import inbisStage.gestionale.repository.RichiestaFerieRepository;
import inbisStage.gestionale.repository.RuoloRepository;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.repository.UtenteRepository;
import inbisStage.gestionale.service.RichiestaFerieService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.core.annotation.Order;

@Configuration
public class DataInitializer {

    @Bean
    @Order(1)
    public CommandLineRunner inizializzaDati(
            PermessoRepository permessoRepository,
            RuoloRepository ruoloRepository) {

        return args -> {
            if (permessoRepository.count() == 0) {
                
            Permesso p1 = new Permesso("DIPENDENTI_LEGGI", true,
                    "Visualizzare i dipendenti", Set.of());
                    
            Permesso p2 = new Permesso("DIPENDENTI_GESTISCI", true,
                    "Inserire e modificare i dipendenti", Set.of());

            Permesso p3 = new Permesso("TIMBRATURE_LEGGI", true,
                    "Visualizzare le presenze", Set.of());

            Permesso p4 = new Permesso("TIMBRATURE_GESTISCI", true,
                    "Gestire le timbrature", Set.of());

            Permesso p5 = new Permesso("FERIE_LEGGI", true,
                    "Visualizzare le richieste di ferie", Set.of());

            Permesso p6 = new Permesso("FERIE_GESTISCI", true,
                    "Creare e gestire richieste di ferie", Set.of());

            Permesso p7 = new Permesso("FERIE_APPROVA", true,
                    "Approvare o rifiutare richieste", Set.of());

            Permesso p8 = new Permesso("UTENTI_LEGGI", true,
                    "Visualizzare gli utenti", Set.of());

            Permesso p9 = new Permesso("UTENTI_GESTISCI", true,
                    "Creare e modificare account", Set.of());

            Permesso p10 = new Permesso("RUOLI_GESTISCI", true,
                    "Gestire i ruoli", Set.of());

            Permesso p11 = new Permesso("PERMESSI_GESTISCI", true,
                    "permette di gestire i permessi", Set.of());

            Permesso p12 = new Permesso("PERMESSI_LEGGI", true,
                    "permette di vedere i permessi", Set.of()); 

            Permesso p13 = new Permesso("RUOLI_LEGGI", true,
                    "permette di vedere tutti i ruoli disponibili", Set.of());
            

            permessoRepository.saveAll(List.of(
                    p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13
            ));
        }else{ System.out.println("Permessi già presenti. Inizializzazione saltata.");
        } 
           if (ruoloRepository.count() == 0) {

            List<Permesso> permessi = permessoRepository.findAll();

            Map<String, Permesso> mappaPermessi = permessi.stream()
                    .collect(Collectors.toMap((Permesso p)->p.getNome(), p -> p));

            Ruolo admin = new Ruolo();
            admin.setNome("ADMIN");
            admin.setDescrizione("Amministratore del gestionale");
            admin.setAttivo(true);
            admin.setPermessi(new HashSet<>(permessi));

            Ruolo manager = new Ruolo();
            manager.setNome("MANAGER");
            manager.setDescrizione("Responsabile di reparto");
            manager.setAttivo(true);
            manager.setPermessi(Set.of(
                    mappaPermessi.get("DIPENDENTI_LEGGI"),
                    mappaPermessi.get("DIPENDENTI_GESTISCI"),
                    mappaPermessi.get("TIMBRATURE_LEGGI"),
                    mappaPermessi.get("TIMBRATURE_GESTISCI"),
                    mappaPermessi.get("FERIE_LEGGI"),
                    mappaPermessi.get("FERIE_GESTISCI"),
                    mappaPermessi.get("FERIE_APPROVA")
            ));

            Ruolo employee = new Ruolo();
            employee.setNome("EMPLOYEE");
            employee.setDescrizione("Dipendente");
            employee.setAttivo(true);
            employee.setPermessi(Set.of(
                    mappaPermessi.get("TIMBRATURE_LEGGI"),
                    mappaPermessi.get("FERIE_LEGGI"),
                    mappaPermessi.get("FERIE_GESTISCI")
            ));

            ruoloRepository.saveAll(List.of(admin, manager, employee));
        }

        System.out.println("Inizializzazione dati completata!");
        }; 
    };
      @Bean 
      @Order(2)
      public CommandLineRunner creaUtenteAdmin(
        UtenteRepository utenteRepository,
        RuoloRepository ruoloRepository,
        PasswordEncoder passwordEncoder) {
           return args ->  {

            if(utenteRepository.findByEmail("admin@test.com").isPresent()) {
                System.out.println("Utente esiste gia!");
                return;
            }
            Ruolo admin = ruoloRepository.findAll()
                  .stream()
                  .filter(r -> r.getNome().equals("ADMIN"))
                  .findFirst()
                  .orElseThrow();
                  Ruolo manager = ruoloRepository.findAll()
                  .stream()
                  .filter(r -> r.getNome().equals("MANAGER"))
                  .findFirst()
                  .orElseThrow();       

            Utente utente = new Utente();
            utente.setNome("Admin");
            utente.setCognome("Test");
            utente.setEmail("admin@test.com");
            utente.setPassword(passwordEncoder.encode("adminTest"));
            utente.setAttivo(true);
            utente.setRuolo(admin);
            utenteRepository.save(utente);

            Utente u2 = new Utente();
            u2.setNome("user1");
            u2.setCognome("user11");
            u2.setEmail("user@string.com");
            u2.setPassword(passwordEncoder.encode("user1User"));
            u2.setAttivo(true);
            u2.setRuolo(manager); 
            utenteRepository.save(u2);
            System.out.print("Utente 'Admin' creato correttamente!");
           };
        }
      
@Bean
@Order(3)
public CommandLineRunner initFerieDettagli(
        UtenteRepository utenteRepository,
        RichiestaFerieRepository richiestaFerieRepository,
        DettagliUtenteRepository dettagliUtenteRepository,
        RichiestaFerieService richiestaFerieService) {

    return args -> {

        Utente utenteAdmin = utenteRepository.findByEmail("admin@test.com")
                .orElseThrow(() -> new UserNotFoundException("utente non trovato"));
        Utente utenteUser = utenteRepository.findByEmail("user@string.com")
                .orElseThrow(() -> new UserNotFoundException("utente non trovato"));

        // Inizializziamo le richieste ferie se non esistono
        if (richiestaFerieRepository.findAll().isEmpty()) {

            List<LocalDate> giorni = List.of(
                    LocalDate.of(2026, 12, 12),
                    LocalDate.of(2026, 12, 13),
                    LocalDate.of(2026, 12, 14)
            );

            RichiestaFerie ferie = new RichiestaFerie();
            ferie.setDipendente(utenteAdmin);
            ferie.setGiorni(giorni);
            ferie.setOre(richiestaFerieService.calcolaOre(giorni));
            ferie.setStato(StatoFerie.DA_APPROVARE);
            
            RichiestaFerie ferie1 = new RichiestaFerie();
            ferie1.setDipendente(utenteUser);
            ferie1.setGiorni(giorni);
            ferie1.setOre(richiestaFerieService.calcolaOre(giorni));
            ferie1.setStato(StatoFerie.DA_APPROVARE);
            
            richiestaFerieRepository.save(ferie1);
            richiestaFerieRepository.save(ferie);
        }

        // Inizializziamo i dettagli lavorativi se non esistono
        if (dettagliUtenteRepository.findByUtenteId(utenteAdmin.getId()).isEmpty()) {

            DettagliUtente dettagliUtente = new DettagliUtente();
            dettagliUtente.setDataAssunzione(LocalDate.of(2026, 3, 3));
            dettagliUtente.setGiorniFerieMassimi(20);
            dettagliUtente.setGiorniFerieRimanenti(20);
            dettagliUtente.setRuoloAziendale("manager");
            dettagliUtente.setUtente(utenteAdmin);
            utenteAdmin.setDettagliUtente(dettagliUtente);
            dettagliUtenteRepository.save(dettagliUtente);
        }
        if (dettagliUtenteRepository.findByUtenteId(utenteUser.getId()).isEmpty()) {
            
            DettagliUtente dettagliUtente2 = new DettagliUtente(); 
            dettagliUtente2.setDataAssunzione(LocalDate.of(2026, 3, 3));
            dettagliUtente2.setGiorniFerieMassimi(20);
            dettagliUtente2.setGiorniFerieRimanenti(20);
            dettagliUtente2.setRuoloAziendale("dipendente");
            dettagliUtente2.setUtente(utenteUser);
            utenteUser.setDettagliUtente(dettagliUtente2);
            dettagliUtenteRepository.save(dettagliUtente2);
        }
    };
}


}
