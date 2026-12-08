/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package testController;


import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.*;


/**
 *
 * @author noemi
 */
public class TestPrenotazioneDaRiallocare extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        creaDatiDiTestSeAssenti();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/PrenotazioniDaRiallocareView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        primaryStage.setTitle("Test Prenotazioni da Riallocare");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");
        List<Prenotazione> salvate = storagePrenotazioni.carica();
        System.out.println("=== Prenotazioni presenti in prenotazioni.dat (" + salvate.size() + ") ===");
        for (Prenotazione p : salvate) {
            System.out.println(p + " | daRiallocare=" + p.isDaRiallocare());
        }
    }

    private void creaDatiDiTestSeAssenti() {
        List<Aula> aule = new ArrayList<>();
        if (!new File("aule.dat").exists()) {
            ArchivioStorage<Aula> storageAule = new FileBinarioStorage<>("aule.dat");
            // Adatta le 4 stringhe ai campi reali del costruttore di Aula
            aule.add(new Aula("A1", "Aula Magna", "Edificio A", "Piano 1", 150, true));
            aule.add(new Aula("B2", "Laboratorio Informatica", "Edificio B", "Piano 0", 60, true));
            aule.add(new Aula("C3", "Aula Inagibile", "Edificio C", "Manutenzione", 80, false));
            storageAule.salva(aule);
        } else {
            aule = new FileBinarioStorage<Aula>("aule.dat").carica();
        }

        List<Docente> docenti = new ArrayList<>();
        if (!new File("docenti.dat").exists()) {
            ArchivioStorage<Docente> storageDocenti = new FileBinarioStorage<>("docenti.dat");
            docenti.add(new Docente("Mario", "Rossi", "m.rossi@unisa.it"));
            docenti.add(new Docente("Laura", "Bianchi", "l.bianchi@unisa.it"));
            storageDocenti.salva(docenti);
        } else {
            docenti = new FileBinarioStorage<Docente>("docenti.dat").carica();
        }

        if (!new File("prenotazioni.dat").exists() && aule.size() >= 3 && docenti.size() >= 2) {
            ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");
            List<Prenotazione> prenotazioni = new ArrayList<>();

            Aula aulaA1 = aule.get(0);
            Aula aulaC3 = aule.get(2);
            Docente docRossi = docenti.get(0);
            Docente docBianchi = docenti.get(1);

            LocalDate domani = LocalDate.now().plusDays(1);
            LocalDate settimanaProssima = LocalDate.now().plusDays(8);

            Prenotazione p1 = new Prenotazione(
                    "PR-001", aulaC3, docRossi, TipoAttivitaEnum.LEZIONE,
                    "Ingegneria del Software", 70, domani,
                    LocalTime.of(9, 0), LocalTime.of(11, 0), true
            );

            PrenotazioneRicorrente p2 = new PrenotazioneRicorrente(
                    "PR-002", aulaC3, docBianchi, TipoAttivitaEnum.ESAME,
                    "Analisi Matematica I", 50, domani,
                    LocalTime.of(14, 0), LocalTime.of(16, 0), true,
                    "SERIE-10", settimanaProssima
            );

            PrenotazioneRicorrente p3 = new PrenotazioneRicorrente(
                    "PR-003", aulaC3, docBianchi, TipoAttivitaEnum.ESAME,
                    "Analisi Matematica I", 50, settimanaProssima,
                    LocalTime.of(14, 0), LocalTime.of(16, 0), true,
                    "SERIE-10", settimanaProssima
            );

            Prenotazione pConfermata = new Prenotazione(
                    "PR-004", aulaA1, docBianchi, TipoAttivitaEnum.SEMINARIO,
                    "Seminario AI", 100, domani,
                    LocalTime.of(9, 0), LocalTime.of(11, 0), false
            );

            prenotazioni.add(p1);
            prenotazioni.add(p2);
            prenotazioni.add(p3);
            prenotazioni.add(pConfermata);
            storagePrenotazioni.salva(prenotazioni);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
