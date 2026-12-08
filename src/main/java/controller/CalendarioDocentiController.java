/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import model.ArchivioStorage;
import model.Docente;
import model.FileBinarioStorage;
import model.Prenotazione;

/**
 * FXML Controller class
 *
 * @author giuse
 */
public class CalendarioDocentiController implements Initializable {

    @FXML
    private Label lblAlert;
    @FXML
    private ComboBox<Docente> cbSelezionaDocente;
    @FXML
    private Label settimanaLabel;
    @FXML
    private GridPane calendarioGrid;
    
    //carico dall'archivio
    private final ArchivioStorage<Docente> storageDocenti = new FileBinarioStorage<>("docenti.dat");
    private final ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");

    private final List<Prenotazione> prenotazioni = new ArrayList<>();
    
    private LocalDate lunediCorrente = LocalDate.now().with(DayOfWeek.MONDAY);

    //formatto le ore e imposto una costante per i giorni della settiamana
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM");
    private static final String[] GIORNI = {"Lunedì", "Martedì", "Mercoledì", "Giovedì", "Venerdì", "Sabato"};
    
    /**
     * @brief Inizializza il controller caricando docenti e prenotazioni dai file binari.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //imposto il comboBox direttamente da storageDocenti (senza passare per una lista)
        cbSelezionaDocente.getItems().setAll(storageDocenti.carica());
        //metto tutte le prenotazioni presenti nello storage nella lista
        prenotazioni.addAll(storagePrenotazioni.carica());
        aggiornaCalendario();
    }    
    
    /**
     * @brief Aggiorna l'intestazione settimanale e ricostruisce la griglia 3x2 con le prenotazioni del docente scelto.
     */
    private void aggiornaCalendario() {
        //cambio testo alla label
        settimanaLabel.setText(lunediCorrente.format(DATA_FMT) + " - " + lunediCorrente.plusDays(5).format(DATA_FMT));
        calendarioGrid.getChildren().clear();

        //docente dal cb
        Docente docenteScelto = cbSelezionaDocente.getValue();
        if (docenteScelto == null) {
            return;
        }

        //ciclo for per scorrere i giorni
        for (int i = 0; i < 6; i++) {
            LocalDate giorno = lunediCorrente.plusDays(i);
            VBox boxGiorno = new VBox(5);
            boxGiorno.setStyle("-fx-border-color: #cccccc; -fx-background-color: white; -fx-padding: 8;");

            Label titolo = new Label(GIORNI[i] + " " + giorno.format(DATA_FMT));
            titolo.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            boxGiorno.getChildren().add(titolo);
            
            //scorro le prenotazioni per vedere se combacia docente e giornata
            for (Prenotazione p : prenotazioni) {
                if (docenteScelto.equals(p.getDocente()) && giorno.equals(p.getData())) {
                    Label pren = new Label(p.getOraInizio() + "-" + p.getOraFine() + " | " + p.getDenominazione());
                    pren.setStyle("-fx-background-color: #ffeaa7; -fx-padding: 3; -fx-font-size: 11px;");
                    pren.setWrapText(true);
                    boxGiorno.getChildren().add(pren);
                }
            }

            //esempio: (lunedì, colonna, riga)
            calendarioGrid.add(boxGiorno, i % 3, i / 3);
        }
    }

    /**
     * @brief Gestisce la selezione del docente dalla ComboBox e aggiorna il calendario.
     * @param event Evento generato dalla selezione nella ComboBox.
     */
    @FXML
    private void selezionaDocente(ActionEvent event) {
        if (cbSelezionaDocente.getValue() == null) {
            mostraErrore("Seleziona un docente dal menu a tendina.");
        } else {
            lblAlert.setText("");
        }
        aggiornaCalendario();
    }

    /**
     * @brief Sposta la vista alla settimana precedente e aggiorna la griglia.
     * @param event Evento generato dal click sul pulsante precedente.
     */
    @FXML
    private void handleSettimanaPrecedente(ActionEvent event) {
        lunediCorrente = lunediCorrente.minusWeeks(1);
        aggiornaCalendario();
    }

    /**
     * @brief Sposta la vista alla settimana successiva e aggiorna la griglia.
     * @param event Evento generato dal click sul pulsante successivo.
     */
    @FXML
    private void handleSettimanaSuccessiva(ActionEvent event) {
        lunediCorrente = lunediCorrente.plusWeeks(1);
        aggiornaCalendario();
    }

    /**
     * @brief Mostra un messaggio di errore in rosso nella label di notifica.
     * @param msg Testo del messaggio di errore da visualizzare.
     */
    private void mostraErrore(String msg) {
        lblAlert.setStyle("-fx-text-fill: #c62828;");
        lblAlert.setText(msg);
    }
    
}
