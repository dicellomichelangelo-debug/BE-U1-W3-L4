package michelangelodicello;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import michelangelodicello.dao.EventoDAO;
import michelangelodicello.dao.LocationDAO;
import michelangelodicello.dao.PartecipazioneDAO;
import michelangelodicello.dao.PersonaDAO;
import michelangelodicello.entities.*;

import java.util.Date;
import java.util.List;

public class Application {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("be-u1-w3-l3");
        EntityManager em = emf.createEntityManager();

        LocationDAO locationDAO = new LocationDAO(em);
        EventoDAO eventoDAO = new EventoDAO(em);
        PersonaDAO personaDAO = new PersonaDAO(em);
        PartecipazioneDAO partecipazioneDAO = new PartecipazioneDAO(em);

        try {
            Location location = new Location();
            location.setNome("Ippodromo SNAI San Siro");
            location.setCitta("Milano");
            locationDAO.save(location);
            System.out.println("Location salvata con successo con ID: " + location.getId());

            Concerto concertoRock = new Concerto();
            concertoRock.setTitolo("Summer Rock Festival 2026");
            concertoRock.setDataEvento(new Date());
            concertoRock.setDescrizione("Il festival estivo rock più atteso dell'anno.");
            concertoRock.setNumeroMassimoPartecipanti(5000);
            concertoRock.setTipoEvento(TipoEvento.PUBBLICO);
            concertoRock.setLocation(location);
            concertoRock.setGenere(GenereConcerto.ROCK);
            concertoRock.setInStreaming(true);

            eventoDAO.save(concertoRock);
            System.out.println("Concerto Rock salvato con successo con ID: " + concertoRock.getId());

            Concerto concertoPop = new Concerto();
            concertoPop.setTitolo("Pop Stars Night");
            concertoPop.setDataEvento(new Date());
            concertoPop.setDescrizione("Serata dedicata alle hit pop.");
            concertoPop.setNumeroMassimoPartecipanti(2000);
            concertoPop.setTipoEvento(TipoEvento.PUBBLICO);
            concertoPop.setLocation(location);
            concertoPop.setGenere(GenereConcerto.POP);
            concertoPop.setInStreaming(false);

            eventoDAO.save(concertoPop);
            System.out.println("Concerto Pop salvato con successo con ID: " + concertoPop.getId());

            Persona persona = new Persona();
            persona.setNome("Alessandro");
            persona.setCognome("Rossi");
            persona.setEmail("alessandro.rossi@email.com");
            persona.setDataDiNascita(new Date(95, 4, 15));
            persona.setSesso(Sesso.UOMO);
            personaDAO.save(persona); // <--- SCOMMENTATO
            System.out.println("Persona salvata con successo con ID: " + persona.getId());

            Partecipazione partecipazione = new Partecipazione();
            partecipazione.setPersona(persona);
            partecipazione.setEvento(concertoRock);
            partecipazione.setStato(StatoPartecipazione.CONFERMATA);
            partecipazioneDAO.save(partecipazione);
            System.out.println("Partecipazione creata con successo con ID: " + partecipazione.getId());
            
        } catch (Exception e) {
            System.err.println("--- Si è verificato un errore durante il salvataggio: ---");
            e.printStackTrace();
        }

        try {
            List<Concerto> concertiStreaming = eventoDAO.getConcertiInStreaming(true);
            if (concertiStreaming.isEmpty()) System.out.println("Nessun concerto in streaming trovato.");
            else
                concertiStreaming.forEach(c -> System.out.println(" > Trovato: " + c.getTitolo() + " (Genere: " + c.getGenere() + ")"));

            List<Concerto> concertiRock = eventoDAO.getConcertiPerGenere(GenereConcerto.ROCK);
            if (concertiRock.isEmpty()) System.out.println("Nessun concerto Rock trovato.");
            else
                concertiRock.forEach(c -> System.out.println(" > Trovato: " + c.getTitolo() + " - In Streaming: " + c.isInStreaming()));

            List<Concerto> concertiPop = eventoDAO.getConcertiPerGenere(GenereConcerto.POP);
            if (concertiPop.isEmpty()) System.out.println("Nessun concerto Pop trovato.");
            else
                concertiPop.forEach(c -> System.out.println(" > Trovato: " + c.getTitolo() + " - In Streaming: " + c.isInStreaming()));

        } catch (Exception e) {
            System.err.println("--- Errore durante l'esecuzione delle Query: ---");
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }
}