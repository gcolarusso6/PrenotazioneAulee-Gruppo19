/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Aula;

/**
 *
 * @author nicol
 */
public class LeMiePrenotazioniController {
    
    @FXML
    private TableColumn<?, ?> attivitaClm;

    @FXML
    private TextField attivitaText;

    @FXML
    private TableColumn<?, ?> aulaClm;

    @FXML
    private ComboBox<?> aulaPick;

    @FXML
    private TextField capMinText;

    @FXML
    private TableColumn<?, ?> capienzaClm;

    @FXML
    private TableColumn<?, ?> codiceClm;

    @FXML
    private TextField codiceText;

    @FXML
    private Button custom;

    @FXML
    private DatePicker data;

    @FXML
    private TableColumn<?, ?> dataClm;

    @FXML
    private Button delete;

    @FXML
    private TableColumn<?, ?> docenteClm;

    @FXML
    private ComboBox<?> docentePick;

    @FXML
    private Button eliminaFuture;

    @FXML
    private ComboBox<?> filtroAttività;

    @FXML
    private ComboBox<?> filtroAula;

    @FXML
    private ComboBox<?> filtroDocente;

    @FXML
    private TableColumn<?, ?> fineClm;

    @FXML
    private TableColumn<?, ?> inizioClm;

    @FXML
    private TextField oraFineText;

    @FXML
    private TextField oraInizioText;

    @FXML
    private Button reset;

    @FXML
    private TableView<?> table;

    @FXML
    private ComboBox<?> tipoAttPick;

    @FXML
    private TableColumn<?, ?> tipoClm;

    @FXML
    void resetFiltri(ActionEvent event) {

    } 
    
    
    
    @FXML
    public void initialize(){
        
    }
}

   