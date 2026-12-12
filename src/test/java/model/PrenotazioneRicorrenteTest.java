/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.time.LocalDate;
import java.time.LocalTime;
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
public class PrenotazioneRicorrenteTest {

    private PrenotazioneRicorrente ricorrente;
    private Prenotazione singola;

    @BeforeEach
    public void setUp() {
        Aula aula = new Aula("A1", "Aula 1", "F2", "1", 50, true);
        Docente docente = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
        LocalDate inizio = LocalDate.of(2026, 12, 14);
        LocalDate fine = LocalDate.of(2026, 12, 28);

        ricorrente = new PrenotazioneRicorrente(
                "PR1", aula, docente, TipoAttivitaEnum.LEZIONE, "IS",
                30, inizio, LocalTime.of(9, 0), LocalTime.of(11, 0),
                false, "SERIE-01", fine
        );
        singola = new Prenotazione(
                "P1", aula, docente, TipoAttivitaEnum.LEZIONE, "IS",
                30, inizio, LocalTime.of(9, 0), LocalTime.of(11, 0), false
        );
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testGeneraDateSettimanaliIntervalloValido() {
        LocalDate inizio = LocalDate.of(2026, 12, 1);
        LocalDate fine = LocalDate.of(2026, 12, 15);

        List<LocalDate> date = PrenotazioneRicorrente.generaDateSettimanali(inizio, fine);

        assertEquals(3, date.size());
        assertEquals(LocalDate.of(2026, 12, 1), date.get(0));
        assertEquals(LocalDate.of(2026, 12, 8), date.get(1));
        assertEquals(LocalDate.of(2026, 12, 15), date.get(2));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testGeneraDateSettimanaliCasiLimiteEInvalidi() {
        LocalDate giorno = LocalDate.of(2026, 12, 1);

        // Estremi coincidenti -> 1 sola data
        List<LocalDate> singolaData = PrenotazioneRicorrente.generaDateSettimanali(giorno, giorno);
        assertEquals(1, singolaData.size());
        assertEquals(giorno, singolaData.get(0));

        // Data fine precedente a data inizio o parametri null -> lista vuota
        assertTrue(PrenotazioneRicorrente.generaDateSettimanali(giorno, giorno.minusDays(1)).isEmpty());
        assertTrue(PrenotazioneRicorrente.generaDateSettimanali(null, giorno).isEmpty());
        assertTrue(PrenotazioneRicorrente.generaDateSettimanali(giorno, null).isEmpty());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaIdSerie() {
        assertTrue(PrenotazioneRicorrente.controllaIdSerie("SERIE-01", ricorrente));
        assertFalse(PrenotazioneRicorrente.controllaIdSerie("SERIE-99", ricorrente));
        assertFalse(PrenotazioneRicorrente.controllaIdSerie(null, ricorrente));
        // Prenotazione normale (non ricorrente) o null -> sempre false
        assertFalse(PrenotazioneRicorrente.controllaIdSerie("SERIE-01", singola));
        assertFalse(PrenotazioneRicorrente.controllaIdSerie("SERIE-01", null));
    }
}
