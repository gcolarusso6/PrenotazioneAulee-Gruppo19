/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
/**
 *
 * @author giuse
 */
public class PrenotazioneTest {

    private Aula aula1;
    private Aula aula2;
    private Aula aulaDisattiva;
    private Docente doc1;
    private Docente doc2;
    private LocalDate domani;
    private Prenotazione prenotazioneBase;

    @BeforeEach
    public void setUp() {
        aula1 = new Aula("A1", "Aula 1", "F2", "1", 60, true);
        aula2 = new Aula("A2", "Aula 2", "F2", "1", 30, true);
        aulaDisattiva = new Aula("A3", "Aula 3", "F2", "0", 100, false);

        doc1 = new Docente("Lidia", "Fotia", "l.fotia@docenti.unisa.it");
        doc2 = new Docente("Sabrina", "Senatore", "s.senatore@docenti.unisa.it");

        domani = LocalDate.now().plusDays(1);
        
        prenotazioneBase = new Prenotazione(
                "P1", aula1, doc1, TipoAttivitaEnum.LEZIONE,
                "Ingegneria del Software", 40,
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false
        );
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testSiSovrapponeA() {
        // Sovrapposizione parziale temporale
        assertTrue(prenotazioneBase.siSovrapponeA(LocalTime.of(10, 0), LocalTime.of(12, 0)));
        // Fasce adiacenti (casi limite: non devono sovrapporsi)
        assertFalse(prenotazioneBase.siSovrapponeA(LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertFalse(prenotazioneBase.siSovrapponeA(LocalTime.of(7, 0), LocalTime.of(9, 0)));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testCorrispondeADocenteEDataEFiltra() {
        assertTrue(prenotazioneBase.corrispondeADocenteEData(doc1, domani));    //docente uguale
        assertFalse(prenotazioneBase.corrispondeADocenteEData(doc2, domani));   //docente diverso
        assertFalse(prenotazioneBase.corrispondeADocenteEData(doc1, domani.plusDays(1)));   //giorno sbagliato
        assertFalse(prenotazioneBase.corrispondeADocenteEData(null, domani));   //controllo null

        // Test filtraggio delle prenotazioni
        Prenotazione altra = new Prenotazione(
                "P2",
                aula2,
                doc2,
                TipoAttivitaEnum.ESAME,
                "Analisi",
                20,
                domani,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                false
        );

        List<Prenotazione> listaDaFiltrare = new ArrayList<>();
        listaDaFiltrare.add(prenotazioneBase);
        listaDaFiltrare.add(altra);
        listaDaFiltrare.add(null);

        List<Prenotazione> filtrate = Prenotazione.filtraPerDocenteEGiorno(
                listaDaFiltrare,
                doc1,
                domani
        );
        assertEquals(1, filtrate.size()); //dimensione uguale a 1 (solo prenotazioneBase)
        assertEquals(prenotazioneBase, filtrate.get(0));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testIsAulaLibera() {
        List<Prenotazione> lista = new ArrayList<>();
        lista.add(prenotazioneBase);

        assertFalse(Prenotazione.isAulaLibera(lista, aula1, domani, LocalTime.of(10, 0), LocalTime.of(12, 0))); //sovrapposizione parziale orari
        assertTrue(Prenotazione.isAulaLibera(lista, aula1, domani, LocalTime.of(11, 0), LocalTime.of(13, 0))); //orari limite
        assertTrue(Prenotazione.isAulaLibera(lista, aula2, domani, LocalTime.of(9, 0), LocalTime.of(11, 0))); // aula diversa
        assertFalse(Prenotazione.isAulaLibera(lista, null, domani, LocalTime.of(9, 0), LocalTime.of(11, 0))); // aula è null
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testIsDocenteLibero() {
        List<Prenotazione> lista = new ArrayList<>();
        lista.add(prenotazioneBase);
        Docente doc1Maiuscolo = new Docente("LIDIA", "FOTIA", "L.FOTIA@DOCENTI.UNISA.IT");

        // Stesso docente (case-insensitive) in fascia sovrapposta -> occupato
        assertFalse(Prenotazione.isDocenteLibero(lista, doc1Maiuscolo, domani, LocalTime.of(10, 0), LocalTime.of(11, 30)));
        // Fascia adiacente -> libero
        assertTrue(Prenotazione.isDocenteLibero(lista, doc1, domani, LocalTime.of(11, 0), LocalTime.of(12, 0)));
        // Altro docente -> libero
        assertTrue(Prenotazione.isDocenteLibero(lista, doc2, domani, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertFalse(Prenotazione.isDocenteLibero(lista, null, domani, LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testFiltraAuleDisponibili() {
        List<Aula> aule = new ArrayList<>();
        aule.add(aula1);
        aule.add(aula2);
        aule.add(aulaDisattiva);
        aule.add(null);

        List<Prenotazione> prenotazioni = new ArrayList<>();
        prenotazioni.add(prenotazioneBase);
        
        // Senza filtro orario (capienza >= 30): passano aula1 e aula2 (aulaDisattiva esclusa)
        List<Aula> senzaOrario = Prenotazione.filtraAuleDisponibili(
                aule, prenotazioni, 30, domani, LocalTime.of(9, 30), LocalTime.of(10, 30), false
        );
        assertEquals(2, senzaOrario.size());

        // Con filtro orario: aula1 è occupata, resta solo aula2
        List<Aula> conOrario = Prenotazione.filtraAuleDisponibili(
                aule, prenotazioni, 30, domani, LocalTime.of(9, 30), LocalTime.of(10, 30), true
        );
        assertEquals(1, conOrario.size());
        assertEquals(aula2, conOrario.get(0));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaAttributi() {
        LocalTime t1 = LocalTime.of(9, 0);
        LocalTime t2 = LocalTime.of(11, 0);

        assertEquals("giusto", Prenotazione.controllaAttributi(
                domani, "50", t1, t2, "P1", aula1, doc1, TipoAttivitaEnum.LEZIONE, "Corso"));
        assertEquals("Data Non Valida", Prenotazione.controllaAttributi(
                LocalDate.now().minusDays(1), "50", t1, t2, "P1", aula1, doc1, TipoAttivitaEnum.LEZIONE, "Corso"));
        assertEquals("Orario Non Valido", Prenotazione.controllaAttributi(
                domani, "50", t2, t1, "P1", aula1, doc1, TipoAttivitaEnum.LEZIONE, "Corso"));
        assertEquals("Capienza deve essere > 0!", Prenotazione.controllaAttributi(
                domani, "0", t1, t2, "P1", aula1, doc1, TipoAttivitaEnum.LEZIONE, "Corso"));
        assertEquals("L'aula selezionata è disattiva!", Prenotazione.controllaAttributi(
                domani, "50", t1, t2, "P1", aulaDisattiva, doc1, TipoAttivitaEnum.LEZIONE, "Corso"));
        assertEquals("Capienza Aula insufficiente!", Prenotazione.controllaAttributi(
                domani, "61", t1, t2, "P1", aula1, doc1, TipoAttivitaEnum.LEZIONE, "Corso"));
        assertThrows(NumberFormatException.class, () -> Prenotazione.controllaAttributi(
                domani, "abc", t1, t2, "P1", aula1, doc1, TipoAttivitaEnum.LEZIONE, "Corso"));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaSovrapposizioni() {
        Prenotazione stessaAula = new Prenotazione(
                "P2", aula1, doc2, TipoAttivitaEnum.SEMINARIO, "Sem", 20,
                domani, LocalTime.of(10, 0), LocalTime.of(12, 0), false
        );
        Prenotazione stessoDocente = new Prenotazione(
                "P3", aula2, doc1, TipoAttivitaEnum.RICEVIMENTO, "Ric", 10,
                domani, LocalTime.of(10, 0), LocalTime.of(12, 0), false
        );
        Prenotazione senzaConflitti = new Prenotazione(
                "P4", aula1, doc1, TipoAttivitaEnum.LEZIONE, "Altro", 20,
                domani, LocalTime.of(11, 0), LocalTime.of(13, 0), false
        );

        assertEquals("Aula Già Occupata", Prenotazione.controllaSovrapposizioni(stessaAula, prenotazioneBase));
        assertEquals("Docente Impegnato!", Prenotazione.controllaSovrapposizioni(stessoDocente, prenotazioneBase));
        assertEquals("giusto", Prenotazione.controllaSovrapposizioni(senzaConflitti, prenotazioneBase));
    }
}
