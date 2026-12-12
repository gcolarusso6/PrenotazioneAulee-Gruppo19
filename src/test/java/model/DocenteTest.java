/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author giuse
 */
public class DocenteTest {

    private Docente docente;

    @BeforeEach
    public void setUp() {
        docente = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaEmailValide() {
        assertTrue(Docente.controllaEmail("m.rossi@unisa.it"));
        assertTrue(Docente.controllaEmail("docente_1@di.unisa.it"));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaEmailNonValide() {
        assertFalse(Docente.controllaEmail(null));
        assertFalse(Docente.controllaEmail(""));
        assertFalse(Docente.controllaEmail("m.rossi.unisa.it"));   // manca @
        assertFalse(Docente.controllaEmail("m.rossi@unisa.i"));    // TLD < 2 caratteri
        assertFalse(Docente.controllaEmail("m rossi@unisa.it"));   // contiene spazio
        assertFalse(Docente.controllaEmail("@unisa.it"));          // manca parte locale
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaMatch() {
        assertTrue(Docente.controllaMatch("", "", "", docente));
        assertTrue(Docente.controllaMatch("Mar", "Ros", "unisa", docente));
        assertFalse(Docente.controllaMatch("Luigi", "Rossi", "", docente));
        assertFalse(Docente.controllaMatch("", "Bianchi", "", docente));
        assertFalse(Docente.controllaMatch("", "", "gmail", docente));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testEqualsECompareTo() {
        Docente stessaEmail = new Docente("Luigi", "Verdi", "m.rossi@unisa.it");
        Docente altroCognome = new Docente("Mario", "Bianchi", "m.bianchi@unisa.it");
        Docente stessoCognomeAltroNome = new Docente("Alberto", "Rossi", "a.rossi@unisa.it");

        assertEquals(docente, stessaEmail);
        assertEquals(docente.hashCode(), stessaEmail.hashCode());
        assertTrue(altroCognome.compareTo(docente) < 0);            // Bianchi < Rossi
        assertTrue(stessoCognomeAltroNome.compareTo(docente) < 0);  // Alberto < Mario
    }
}
