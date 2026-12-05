/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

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
    private Label messaggio;
    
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
            messaggio.setText("Inserire username e password.");
            return;
        }
        
        if (user.equals("segreteria") && pass.equals("12345")) {
            messaggio.setText("Autenticazione effettuata con successo!");
            
        } else {
            messaggio.setText("Username o password errati.");
        }
    }
    
    /**
     * @brief Inizializza la schermata di autenticazione.
     *
     * Pulisce l'etichetta dei messaggi al caricamento della schermata.
     */
    @FXML
    public void initialize() {
        messaggio.setText("");
    }
}
