/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package testController;

/**
 *
 * @author giuse
 */
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.*;
import controller.*;

public class TestCreazionePrenotazioneMain extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // 1. Popola aule.dat e docenti.dat solo al primo avvio
        creaDatiDiTestSeAssenti();

        // 2. Carica la vista FXML (adatta il percorso se il file è in un'altra cartella)
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CreazionePrenotazioneView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        primaryStage.setTitle("Test Creazione Prenotazione");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        // 3. Alla chiusura della finestra verifica cosa è stato salvato su file binario
        ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");
        List<Prenotazione> salvate = storagePrenotazioni.carica();
        System.out.println("=== Prenotazioni presenti in prenotazioni.dat (" + salvate.size() + ") ===");
        for (Prenotazione p : salvate) {
            System.out.println(p);
        }
    }

    private void creaDatiDiTestSeAssenti() {
        if (!new File("aule.dat").exists()) {
            ArchivioStorage<Aula> storageAule = new FileBinarioStorage<>("aule.dat");
            List<Aula> aule = new ArrayList<>();
            
            storageAule.salva(aule);
        }

        if (!new File("docenti.dat").exists()) {
            ArchivioStorage<Docente> storageDocenti = new FileBinarioStorage<>("docenti.dat");
            List<Docente> docenti = new ArrayList<>();
            // ADATTA i parametri ai costruttori reali della tua classe Docente
            docenti.add(new Docente("Mario", "Rossi", "m.rossi@unisa.it"));
            docenti.add(new Docente("Laura", "Bianchi", "l.bianchi@unisa.it"));
            storageDocenti.salva(docenti);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
