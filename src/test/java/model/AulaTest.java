/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.util.Arrays;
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

public class AulaTest {

    private Aula aulaAttiva;
    private Aula aulaDisattiva;

    @BeforeEach
    public void setUp() {
        aulaAttiva = new Aula("A101", "Aula Magna", "F2", "1", 100, true);
        aulaDisattiva = new Aula("B202", "Lab Reti", "F3", "2", 40, false);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testVerificaCapienzaValidaECasiLimite() {
        assertEquals(1, Aula.verificaCapienza("1"));
        assertEquals(100, Aula.verificaCapienza("100"));
        assertEquals(-1, Aula.verificaCapienza("0"));
        assertEquals(-1, Aula.verificaCapienza("-10"));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testVerificaCapienzaFormatoNonValido() {
        assertThrows(NumberFormatException.class, () -> Aula.verificaCapienza("abc"));
        assertThrows(NumberFormatException.class, () -> Aula.verificaCapienza(""));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testVerificaCapienzaMinimaValidaECasiLimite() {
        assertEquals(0, Aula.verificaCapienzaMinima("0"));
        assertEquals(50, Aula.verificaCapienzaMinima("50"));
        assertEquals(-1, Aula.verificaCapienzaMinima("-1"));
        assertThrows(NumberFormatException.class, () -> Aula.verificaCapienzaMinima("xyz"));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testMatch() {
        // Tutti i filtri vuoti -> corrisponde sempre
        assertTrue(Aula.match("", "", "", "", "", aulaAttiva));
        // Corrispondenza parziale + capienza esatta (caso limite)
        assertTrue(Aula.match("A10", "Magna", "1", "F2", "100", aulaAttiva));
        // Capienza richiesta superiore a quella dell'aula
        assertFalse(Aula.match("", "", "", "", "101", aulaAttiva));
        // Un solo filtro errato (edificio)
        assertFalse(Aula.match("A101", "Magna", "1", "F3", "50", aulaAttiva));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testSoddisfaRequisiti() {
        assertTrue(aulaAttiva.soddisfaRequisiti(100));   // attiva e capienza limite
        assertFalse(aulaAttiva.soddisfaRequisiti(101));  // attiva ma capienza insufficiente
        assertFalse(aulaDisattiva.soddisfaRequisiti(20)); // capienza ok ma disattiva
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testFiltraAttive() {
        assertTrue(Aula.filtraAttive(null).isEmpty());

        List<Aula> elenco = Arrays.asList(aulaAttiva, aulaDisattiva, null);
        List<Aula> attive = Aula.filtraAttive(elenco);

        assertEquals(1, attive.size());
        assertEquals(aulaAttiva, attive.get(0));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testEqualsEHashCode() {
        Aula stessoCodice = new Aula("A101", "Altro Nome", "F9", "0", 10, false);
        assertEquals(aulaAttiva, stessoCodice);
        assertEquals(aulaAttiva.hashCode(), stessoCodice.hashCode());
        assertNotEquals(aulaAttiva, aulaDisattiva);
        assertNotEquals(aulaAttiva, null);
    }
}
