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
        docente = new Docente("Leonardo", "Rundo", "lrundo@docenti.unisa.it");
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaEmailValide() {
        assertTrue(Docente.controllaEmail("docente_1@di.unisa.it")); //controllo formato mail
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaEmailNonValide() {
        assertFalse(Docente.controllaEmail(null));
        assertFalse(Docente.controllaEmail(""));
        assertFalse(Docente.controllaEmail("v.zampoli.docenti.unisa.it"));   // manca @
        assertFalse(Docente.controllaEmail("n.capuano@unisa.i"));    // dominio < 2 caratteri
        assertFalse(Docente.controllaEmail("m rossi@unisa.it"));   // contiene spazio
        assertFalse(Docente.controllaEmail("@docenti.unisa.it"));          // manca parte locale
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testControllaMatch() {
        assertTrue(Docente.controllaMatch("", "", "", docente));
        assertTrue(Docente.controllaMatch("L", "Run", "unisa", docente));
        assertFalse(Docente.controllaMatch("Luca", "Greco", "", docente));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testEqualsECompareTo() {
        Docente stessaEmail = new Docente("Luigi", "Verdi", "lrundo@docenti.unisa.it");
        Docente altroCognome = new Docente("Leonardo", "Rossi", "l.rossi@docenti.unisa.it");
        Docente stessoCognomeAltroNome = new Docente("Alberto", "Rossi", "a.rossi@unisa.it");

        assertEquals(docente, stessaEmail);
        assertEquals(docente.hashCode(), stessaEmail.hashCode());
        assertTrue(altroCognome.compareTo(docente) < 0); // Rossi < Rundo
        assertTrue(stessoCognomeAltroNome.compareTo(altroCognome) < 0); // Alberto < Leonardo
    }
}
