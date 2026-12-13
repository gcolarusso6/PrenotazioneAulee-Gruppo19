/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author giuse
 */
public class FileBinarioStorageTest {

    private static final String TEST_FILE = "test_archivio_junit.dat";
    private FileBinarioStorage<Aula> storage;

    @BeforeEach
    public void setUp() {
        new File(TEST_FILE).delete(); //se non esiste, non fa nulla
        storage = new FileBinarioStorage<>(TEST_FILE);
    }

    @AfterEach
    public void tearDown() {
        File f = new File(TEST_FILE); //se esiste già, non fa nulla
        if (f.exists()) {
            f.delete();
        }
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testSalvaECaricaCorrettamente() {
        Aula a1 = new Aula("A1", "Aula 1", "F2", "1", 50, true);
        Aula a2 = new Aula("A2", "Aula 2", "F2", "2", 80, false);
        List<Aula> daSalvare = new ArrayList<>();
        daSalvare.add(a1);
        daSalvare.add(a2);

        List<Aula> salvati = storage.salva(daSalvare);
        assertEquals(2, salvati.size());

        List<Aula> caricati = storage.carica();
        assertEquals(2, caricati.size());
        assertEquals(a1, caricati.get(0));
        assertEquals(a2, caricati.get(1));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testSalvaListaNullRestituisceNull() {
        assertNull(storage.salva(null));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testCaricaFileInesistenteRestituisceListaVuota() {
        List<Aula> caricati = storage.carica();
        assertNotNull(caricati);
        assertTrue(caricati.isEmpty());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testCaricaRimuoveElementiNull() {
        Aula a1 = new Aula("A1", "Aula 1", "F2", "1", 50, true);
        List<Aula> daSalvare = new ArrayList<>();
        daSalvare.add(a1);
        daSalvare.add(null);
        storage.salva(daSalvare);

        List<Aula> caricati = storage.carica();
        assertEquals(1, caricati.size());
        assertEquals(a1, caricati.get(0));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testCaricaFileCorrottoRestituisceListaVuota() throws IOException {
        try (FileWriter fw = new FileWriter(TEST_FILE)) {
            fw.write("contenuto binario non valido");
        }

        List<Aula> caricati = storage.carica();
        //scatola presente, ma vuota
        assertNotNull(caricati);
        assertTrue(caricati.isEmpty());
    }
}
