/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.time.LocalDate;
import java.time.LocalTime;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.*;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * 
 * @author nicol
 */

public class VisualizzaAuleController {
    private ArchivioStorage<Aula> storage = new FileBinarioStorage<>("aule.dat");
    private ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");

    @FXML
    private Button applica;

    @FXML
    private Button azzera;

    @FXML
    private TableColumn<Aula, Integer> capienzaClm;

    @FXML
    private TextField capienzaFiltro;

    @FXML
    private TableColumn<Aula, String> codiceClm;

    @FXML
    private TableColumn<Aula, String> edificioClm;

    @FXML
    private TextField edificioFiltro;

    @FXML
    private Button last;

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

    @FXML
    void applicaFiltri(ActionEvent event) {

    }

    @FXML
    void azzeraFiltri(ActionEvent event) {

    }

    @FXML
    void lastMinute(ActionEvent event) {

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
        boolean att = isOccupataAdesso(r.getValue());  // verifico se la singola aula è occupata adesso
        return new SimpleStringProperty(att ? "Disponibile" : "Occupata");
        });
        
        last.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());  // il bottone prenota ora attivo solo se viene selezionata un'aula
    }
}
