/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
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
            errore.setText("Autenticazione effettuata con successo!");
            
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
