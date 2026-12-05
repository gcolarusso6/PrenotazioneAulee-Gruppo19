/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.time.LocalDate;
import java.time.LocalTime;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.*;

/**
 *
 * @author nicol
 */
public class LeMiePrenotazioniController {
    private ArchivioStorage<Prenotazione> storage = new FileBinarioStorage<>("prenotazioni.dat");
    private ArchivioStorage<Aula> storageAule = new FileBinarioStorage<>("aule.dat");
    private ArchivioStorage<Docente> storageDocenti = new FileBinarioStorage<>("docenti.dat");

    @FXML
    private TableColumn<Prenotazione, String> attivitaClm;

    @FXML
    private TextField attivitaText;
    @FXML
    private Label errore;
    @FXML
    private TableColumn<Prenotazione, Aula> aulaClm;

    @FXML
    private ComboBox<Aula> aulaPick;

    @FXML
    private TextField capMinText;

    @FXML
    private TableColumn<Prenotazione, Integer> capienzaClm;

    @FXML
    private TableColumn<Prenotazione, String> codiceClm;

    @FXML
    private TextField idText;

    @FXML
    private Button custom;

    @FXML
    private DatePicker data;

    @FXML
    private TableColumn<Prenotazione, LocalDate> dataClm;

    @FXML
    private Button delete;

    @FXML
    private TableColumn<Prenotazione, Docente> docenteClm;

    @FXML
    private ComboBox<Docente> docentePick;

    @FXML
    private Button eliminaFuture;

    @FXML
    private ComboBox<TipoAttivitaEnum> filtroAttività;

    @FXML
    private ComboBox<Aula> filtroAula;

    @FXML
    private ComboBox<Docente> filtroDocente;

    @FXML
    private TableColumn<Prenotazione, LocalTime> fineClm;

    @FXML
    private TableColumn<Prenotazione, LocalTime> inizioClm;

    @FXML
    private ComboBox<LocalTime> oraFineBox;

    @FXML
    private ComboBox<LocalTime> oraInizioBox;

    @FXML
    private Button reset;

    @FXML
    private TableView<Prenotazione> table;

    @FXML
    private ComboBox<TipoAttivitaEnum> tipoAttPick;

    @FXML
    private TableColumn<Prenotazione, TipoAttivitaEnum> tipoClm;
    private ObservableList<Prenotazione> prenotazioni = FXCollections.observableArrayList();
    private ObservableList<Prenotazione> prenotazioniFiltrate = FXCollections.observableArrayList();

    @FXML
    void resetFiltri(ActionEvent event) {
        filtroAula.setValue(null);
        filtroDocente.setValue(null);
        filtroAttività.setValue(null);
        prenotazioniFiltrate.clear();
        table.setItems(prenotazioni);
    }
    @FXML
    void filtraAula(ActionEvent event) {
    aggiornaFiltri();
    }

    @FXML
    void filtraDocente(ActionEvent event) {
    aggiornaFiltri();
    }

    @FXML
    void filtraAttivita(ActionEvent event) {
    aggiornaFiltri();
    }


    private void aggiornaFiltri() {
    Aula aulaScelta = filtroAula.getValue();
    Docente docenteScelto = filtroDocente.getValue();
    TipoAttivitaEnum attivitaScelta = filtroAttività.getValue();

    if (aulaScelta == null && docenteScelto == null && attivitaScelta == null) {
        table.setItems(prenotazioni);
        return;
    }

    prenotazioniFiltrate.clear();

    for (Prenotazione p : prenotazioni) {
        boolean matchAula = (aulaScelta == null) || p.getAula().equals(aulaScelta);
        boolean matchDocente = (docenteScelto == null) || p.getDocente().equals(docenteScelto);
        boolean matchAttivita = (attivitaScelta == null) || p.getTipoAttivita().equals(attivitaScelta);

        if (matchAula && matchDocente && matchAttivita) {
            prenotazioniFiltrate.add(p);
        }
    }

    table.setItems(prenotazioniFiltrate);
}

    
    
    
    @FXML
    public void initialize(){
        prenotazioni.addAll(storage.carica());
            // elimino le vecchie prenotazioni che non servono oramai più
        boolean rimosse = prenotazioni.removeIf(p -> p.getData().isBefore(LocalDate.now()));
        if (rimosse) {
        storage.salva(prenotazioni);
        }
        // gestisco tutti i ComboBox
        ObservableList<Aula> listaAule = FXCollections.observableArrayList(storageAule.carica());
        aulaPick.setItems(listaAule);
        filtroAula.setItems(listaAule);
        ObservableList<Docente> listaDocenti = FXCollections.observableArrayList(storageDocenti.carica());
        docentePick.setItems(listaDocenti);
        filtroDocente.setItems(listaDocenti);
        
        table.setItems(prenotazioni);
        codiceClm.setCellValueFactory(new PropertyValueFactory("id"));
        dataClm.setCellValueFactory(new PropertyValueFactory("data"));
        inizioClm.setCellValueFactory(new PropertyValueFactory("oraInizio"));
        fineClm.setCellValueFactory(new PropertyValueFactory("oraFine"));
        aulaClm.setCellValueFactory(new PropertyValueFactory("aula"));
        docenteClm.setCellValueFactory(new PropertyValueFactory("docente"));
        tipoClm.setCellValueFactory(new PropertyValueFactory("tipoAttivita"));
        attivitaClm.setCellValueFactory(new PropertyValueFactory("denominazione"));

        
        custom.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        eliminaFuture.setDisable(true);
        // creo Listener ogni volta che clicco una prenotazione dalla tableView per la gestione del bottone eliminaFuture
        table.getSelectionModel().selectedItemProperty().addListener((obs, vecchiaSelezione, nuovaSelezione) -> {
        if (nuovaSelezione != null && nuovaSelezione instanceof PrenotazioneRicorrente) {
        eliminaFuture.setDisable(false); //ATTIVA il bottone se è ricorrente
        } else {
        eliminaFuture.setDisable(true);
        }
        });
        
        
        
        
    }
}

   