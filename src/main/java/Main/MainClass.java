package Main;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author giuse
 */

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @file Main.java
 * @brief Classe di avvio dell'applicazione JavaFX di gestione prenotazione aule.
 */
public class MainClass extends Application {

    /** Percorso del file FXML della schermata di autenticazione (verifica il nome esatto in /view/). */
    private static final String FXML_AUTENTICAZIONE = "/view/AutenticazioneOperatoreView.fxml";

    /**
     * @brief Inizializza e visualizza la finestra principale caricando la vista di autenticazione.
     * @param primaryStage Lo Stage principale fornito dal runtime JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(FXML_AUTENTICAZIONE));
            Scene scene = new Scene(root);

            primaryStage.setTitle("Gestione Prenotazione Aule - Accesso");
            primaryStage.setScene(scene);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException | NullPointerException e) {
            System.err.println("Errore durante il caricamento della schermata di autenticazione: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * @brief Punto di ingresso dell'applicazione.
     * @param args Argomenti da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
