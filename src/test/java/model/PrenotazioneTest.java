/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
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

        doc1 = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
        doc2 = new Docente("Laura", "Bianchi", "l.bianchi@unisa.it");

        domani = LocalDate.now().plusDays(1);
        prenotazioneBase = new Prenotazione(
                "P1", aula1, doc1, TipoAttivitaEnum.LEZIONE,
                "Ingegneria del Software", 40,
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false
        );
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testParseOrario() {
        assertEquals(LocalTime.of(9, 0), Prenotazione.parseOrario("9:00"));
        assertEquals(LocalTime.of(9, 30), Prenotazione.parseOrario(" 09:30 "));
        assertEquals(LocalTime.of(14, 15), Prenotazione.parseOrario("14:15"));
        assertNull(Prenotazione.parseOrario(null));
        assertNull(Prenotazione.parseOrario("   "));
        assertNull(Prenotazione.parseOrario("25:00"));
        assertNull(Prenotazione.parseOrario("non_valido"));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testSiSovrapponeA() {
        // Sovrapposizione parziale
        assertTrue(prenotazioneBase.siSovrapponeA(LocalTime.of(10, 0), LocalTime.of(12, 0)));
        // Fasce adiacenti (casi limite: non devono sovrapporsi)
        assertFalse(prenotazioneBase.siSovrapponeA(LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertFalse(prenotazioneBase.siSovrapponeA(LocalTime.of(7, 0), LocalTime.of(9, 0)));
        // Parametri null
        assertFalse(prenotazioneBase.siSovrapponeA(null, LocalTime.of(10, 0)));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testCorrispondeADocenteEDataEFiltra() {
        assertTrue(prenotazioneBase.corrispondeADocenteEData(doc1, domani));
        assertFalse(prenotazioneBase.corrispondeADocenteEData(doc2, domani));
        assertFalse(prenotazioneBase.corrispondeADocenteEData(doc1, domani.plusDays(1)));
        assertFalse(prenotazioneBase.corrispondeADocenteEData(null, domani));

        Prenotazione altra = new Prenotazione(
                "P2", aula2, doc2, TipoAttivitaEnum.ESAME, "Analisi", 20,
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false
        );
        List<Prenotazione> filtrate = Prenotazione.filtraPerDocenteEGiorno(
                Arrays.asList(prenotazioneBase, altra, null), doc1, domani
        );
        assertEquals(1, filtrate.size());
        assertEquals(prenotazioneBase, filtrate.get(0));
        assertTrue(Prenotazione.filtraPerDocenteEGiorno(null, doc1, domani).isEmpty());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testIsAulaLibera() {
        List<Prenotazione> lista = Collections.singletonList(prenotazioneBase);

        assertFalse(Prenotazione.isAulaLibera(lista, aula1, domani, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertTrue(Prenotazione.isAulaLibera(lista, aula1, domani, LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertTrue(Prenotazione.isAulaLibera(lista, aula2, domani, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertTrue(Prenotazione.isAulaLibera(null, aula1, domani, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertFalse(Prenotazione.isAulaLibera(lista, null, domani, LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testIsDocenteLibero() {
        List<Prenotazione> lista = Collections.singletonList(prenotazioneBase);
        Docente doc1Maiuscolo = new Docente("Mario", "Rossi", "M.ROSSI@UNISA.IT");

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
        List<Aula> aule = Arrays.asList(aula1, aula2, aulaDisattiva, null);
        List<Prenotazione> prenotazioni = Collections.singletonList(prenotazioneBase);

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
