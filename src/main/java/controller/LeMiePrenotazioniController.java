/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.time.LocalDate;
import java.time.LocalTime;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.*;

/**
 *
 * @author nicol
 */
public class LeMiePrenotazioniController {
    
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

    @FXML
    void resetFiltri(ActionEvent event) {

    } 
    
    
    
    @FXML
    public void initialize(){
        
    }
}

   