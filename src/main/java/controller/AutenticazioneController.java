/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.io.IOException;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.Duration;

/**
 *
 * @author aless
 */
public class AutenticazioneController {
        
    @FXML
    private Button login;

    @FXML
    private TextField username;

    @FXML
    private PasswordField password;

    @FXML
    private Label errore;
    private PauseTransition pausaErrore;
    private static final String FXML_CREAZIONE = "/view/CreazionePrenotazioneView.fxml";
    
    /**
     * @brief Verifica le credenziali inserite dall'operatore.
     *
     * Controlla che i campi non siano vuoti e confronta
     * le credenziali inserite con quelle previste.
     *
     * @param event evento generato dalla pressione del pulsante Accedi.
     */
    @FXML
    void autentica(ActionEvent event) {
        String user = username.getText();
        String pass = password.getText();
        
        if (user.trim().isEmpty() || pass.isEmpty()) {
            mostraErrore("Inserire username e password.");
            return;
        }
        
        if (user.equals("segreteria") && pass.equals("12345")) {
            try {
        // carico la pagina a cui voglio passare
        Parent root = FXMLLoader.load(getClass().getResource(FXML_CREAZIONE));

        //cast necessario per .getScene
        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(root);
        scene.getWindow().sizeToScene();
    } catch (IOException | NullPointerException e) {
        mostraErrore("Errore caricamento vista, Impossibile aprire la schermata di HomePage:\n" + e.getMessage());
    }
            
        } else {
            mostraErrore("Username o password errati.");
        }
    }
    /**
     * @brief Visualizza temporaneamente un messaggio di errore in rosso nell'apposita etichetta.
     * @param[in] testo Il messaggio di errore da mostrare all'utente.
     * @pre Il componente grafico errore deve essere inizializzato e configurato in SceneBuilder.
     * @post Il testo viene mostrato in rosso per 2 secondi e successivamente cancellato.
     */
        private void mostraErrore(String testo) {

            if (pausaErrore != null) {             //cancello se un'altro timer è in esecuzione
                pausaErrore.stop();
            }

            errore.setStyle("-fx-text-fill: red;");   //testo in Rosso
            errore.setText(testo);        

            pausaErrore = new PauseTransition(Duration.seconds(2));   
            pausaErrore.setOnFinished(event -> errore.setText(""));     // dura 2 secondi e poi torna vuoto
            pausaErrore.play();
}
    
    /**
     * @brief Inizializza la schermata di autenticazione.
     *
     * Pulisce l'etichetta dei messaggi al caricamento della schermata.
     */
    @FXML
    public void initialize() {
        errore.setText("");
    }
}
