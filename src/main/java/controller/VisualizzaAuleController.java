/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import javafx.animation.PauseTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.*;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * 
 * @author nicol
 */

public class VisualizzaAuleController {
    private ArchivioStorage<Aula> storage = new FileBinarioStorage<>("aule.dat");
    private ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");
    private static final String FXML_CREAZIONE = "/view/CreazionePrenotazioneView.fxml";
    private LocalDate lunediCorrente = LocalDate.now().with(DayOfWeek.MONDAY);

    
    @FXML
    private Button applica;

    @FXML
    private Button azzera;

    @FXML
    private TableColumn<Aula, Integer> capienzaClm;

    @FXML
    private TextField capienzaFiltro;
    @FXML
    private Label errore;
    @FXML
    private TableColumn<Aula, String> codiceClm;

    @FXML
    private TableColumn<Aula, String> edificioClm;

    @FXML
    private TextField edificioFiltro;

    @FXML
    private Button prenota;
    @FXML
    private GridPane calendario;

    @FXML
    private TableColumn<Aula, String> liveClm;

    @FXML
    private TableColumn<Aula, String> nomeClm;

    @FXML
    private TextField nomeFiltro;

    @FXML
    private Button settPrec;

    @FXML
    private Button settSucc;

    @FXML
    private TableView<Aula> table;
    
    private ObservableList<Aula> list = FXCollections.observableArrayList();
    private ObservableList<Prenotazione> listPrenotazioni = FXCollections.observableArrayList();
    private ObservableList<Aula> listFiltrata = FXCollections.observableArrayList();
    private PauseTransition pausaErrore;
        /**
     * @brief Visualizza temporaneamente un messaggio di errore in rosso nell'apposita etichetta.
     * @param[in] il testo del messaggio di errore da mostrare all'utente.
     * @pre Il componente deve essere inizializzato e gestito in SceneBuilder.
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


    @FXML
    void applicaFiltri(ActionEvent event) {
        String nome = nomeFiltro.getText();
        String edificio=edificioFiltro.getText();
        String capienza = capienzaFiltro.getText();
        int capienzaMinima=0;
    try{
        capienzaMinima = capienza.isEmpty() ? 0 : Integer.parseInt(capienza);
        if (capienzaMinima < 0) {
            mostraErrore("La capienza deve essere maggiore o uguale a 0!");
            return;
        }
    }
    catch(NumberFormatException e){        // eccezione se nel campo di Capienza non metto un int
        mostraErrore("Inserisci un valore valido per la capienza!");
        return;
    }
    if (nome.isEmpty() && capienza.isEmpty() && edificio.isEmpty()) {
        table.setItems(list);
        return;
    }
    listFiltrata.clear();

    for (Aula aula : list) {
        boolean matchNome = nome.isEmpty() || aula.getNome().contains(nome);
        boolean matchCapienza = capienza.isEmpty() || aula.getCapienza() >= capienzaMinima;
        boolean matchEdificio = edificio.isEmpty() || aula.getEdificio().contains(edificio);

        if (matchNome && matchCapienza && matchEdificio) {  // chi è idoneo al match lo metto nella nuova lista
            listFiltrata.add(aula);
        }
    }
    table.setItems(listFiltrata);
    }

    @FXML
    void azzeraFiltri(ActionEvent event) {
        table.setItems(list);
        listFiltrata.clear();
        nomeFiltro.clear();
        edificioFiltro.clear();
        capienzaFiltro.clear();
    }

    @FXML
    void prenotaOra(ActionEvent event) {
        Aula aulaScelta = table.getSelectionModel().getSelectedItem();
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_CREAZIONE));
        Parent root = loader.load();    // instanzio la VIEW
        CreazionePrenotazioneViewController controller = loader.getController();
        controller.setAulaScelta(aulaScelta);   // chiamo metodo al controller per selezionare l'Aula desiderata

        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(root);
        scene.getWindow().sizeToScene();
    } catch (IOException | NullPointerException e) {
        mostraErrore("Errore caricamento vista");
    }
}
    
    private void aggiornaCalendario() {
    Aula aulaScelta = table.getSelectionModel().getSelectedItem();
    calendario.getChildren().clear(); // <-- sostituisci con l'fx:id del tuo GridPane

    if (aulaScelta == null) {
        return;
    }

    String[] nomiGiorni = {"Lunedì", "Martedì", "Mercoledì", "Giovedì", "Venerdì", "Sabato"};

    for (int i = 0; i < 6; i++) {
        LocalDate giorno = lunediCorrente.plusDays(i);

        // Creo un riquadro verticale per il singolo giorno
        VBox boxGiorno = new VBox(5);
        boxGiorno.setStyle("-fx-border-color: #cccccc; -fx-background-color: white; -fx-padding: 8;");

        // Intestazione del giorno (es. "Lunedì 07/12")
        Label titolo = new Label(nomiGiorni[i] + " (" + giorno.getDayOfMonth() + "/" + giorno.getMonthValue() + ")");
        titolo.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        boxGiorno.getChildren().add(titolo);

        // Cerco tutte le prenotazioni dell'aula scelta in questo giorno
        boolean haPrenotazioni = false;
        for (Prenotazione p : listPrenotazioni) {
            if (p.getAula().equals(aulaScelta) && p.getData().equals(giorno)) {
                Label rigaPren = new Label(p.getOraInizio() + " - " + p.getOraFine() + " | " + p.getDenominazione());
                rigaPren.setStyle("-fx-background-color: #ffeaa7; -fx-padding: 3; -fx-font-size: 11px;");
                boxGiorno.getChildren().add(rigaPren);
                haPrenotazioni = true;
            }
        }

        if (!haPrenotazioni) {
            Label libera = new Label("Nessuna prenotazione");
            libera.setStyle("-fx-text-fill: gray; -fx-font-style: italic; -fx-font-size: 11px;");
            boxGiorno.getChildren().add(libera);
        }

        // Calcolo colonna (0, 1, 2) e riga (0 sopra, 1 sotto) per la griglia 2x3
        int col = i % 3;
        int row = i / 3;
        calendario.add(boxGiorno, col, row);
    }
}

    @FXML
    void settPrec(ActionEvent event) {

    }

    @FXML
    void settSucc(ActionEvent event) {

    }
    
    private boolean isOccupataAdesso(Aula a) {
    LocalDate oggi = LocalDate.now();
    LocalTime adesso = LocalTime.now();

    for (Prenotazione p : listPrenotazioni) {
        if (p.getAula().equals(a) && p.getData().equals(oggi)) {
            if (adesso.isAfter(p.getOraInizio()) && adesso.isBefore(p.getOraFine()))  // occupata se adesso è dopo l'ora di inizio e prima dell'ora di fine
                return true;
        }
    }
    return false;
}
    @FXML
    public void initialize(){
        list.addAll(storage.carica());
        listPrenotazioni.addAll(storagePrenotazioni.carica());
        list.removeIf(a -> !a.isAttiva());  // itera tutta la lista e rimuove se a.isAttiva() restituisce un false (AULA DISATTIVA)
        table.setItems(list);
        codiceClm.setCellValueFactory(new PropertyValueFactory("codice"));
        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));
        edificioClm.setCellValueFactory(new PropertyValueFactory("edificio"));
        capienzaClm.setCellValueFactory(new PropertyValueFactory("capienza"));
        liveClm.setCellValueFactory(r -> {
        boolean occupata = isOccupataAdesso(r.getValue());  // verifico se la singola aula è occupata adesso
        return new SimpleStringProperty(occupata ? "Occupata" : "Disponibile");
        });
        
        prenota.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());  // il bottone prenota ora attivo solo se viene selezionata un'aula
    }
}
