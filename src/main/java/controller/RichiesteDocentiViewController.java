/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

/**
 * FXML Controller class
 *
 * @author giuse
 */

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class RichiesteDocentiViewController {

    /** URL del foglio Google con le risposte. */
    private static final String LINK_RISPOSTE =
        "https://docs.google.com/spreadsheets/d/1aL0yhd754gl-t1GVmhebTkGgKuF_PtuhL_EFFfG65zI/edit?usp=sharing";

    /** Nome del file FXML della schermata di creazione prenotazione (da aggiornare se diverso). */
    private static final String FXML_CREAZIONE = "/view/CreazionePrenotazioneView.fxml";
    /**
     * @brief Apre nel browser predefinito il foglio Google delle risposte.
     * @param event Evento generato dal clic sul pulsante "Apri Risposte Docenti nel Browser".
     */
    @FXML
    private void ApriRisposte(ActionEvent event) {
        try {
            // Converte la stringa in un oggetto URI e chiede al sistema operativo
            // di aprirlo con il browser predefinito
            Desktop.getDesktop().browse(new URI(LINK_RISPOSTE));
        } catch (Exception e) {
            mostraErrore("Errore apertura link", "Impossibile aprire il foglio delle risposte:\n" + e.getMessage());
        }
    }

    /**
     * @brief Carica CreazionePrenotazioneView nella finestra corrente.
     * @param event Evento generato dal clic del pulsante "Vai a Creazione Prenotazione".
     */
    @FXML
private void ApriCreazionePrenotazione(ActionEvent event) {
    try {
        // carico la pagina a cui voglio passare
        Parent root = FXMLLoader.load(getClass().getResource(FXML_CREAZIONE));

        //cast necessario per .getScene
        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(root);
        scene.getWindow().sizeToScene();
    } catch (IOException | NullPointerException e) {
        mostraErrore("Errore caricamento vista", "Impossibile aprire la schermata di creazione prenotazione:\n" + e.getMessage());
    }
}

    /**
     * @brief Mostra una finestra di dialogo di errore bloccante.
     * @param titolo Titolo della finestra di avviso.
     * @param messaggio Testo descrittivo dell'errore da mostrare all'utente.
     */
    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);                        
        alert.setContentText(messaggio);                // Inserisce il messaggio di dettaglio
        alert.showAndWait();                            
    }
}
