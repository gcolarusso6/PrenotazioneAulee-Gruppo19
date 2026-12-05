/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;
import model.Aula;
import view.GestioneAuleView;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
/**
 *
 * @author nicol
 */
public class GestioneAuleController {

    @FXML
    private Button add;

    @FXML
    private Button applica;

    @FXML
    private TableColumn<?, ?> capienzaClm;

    @FXML
    private TextField capienzaFiltro;

    @FXML
    private TextField capienzaText;

    @FXML
    private CheckBox checkAttiva;

    @FXML
    private TableColumn<?, ?> codiceClm;

    @FXML
    private TextField codiceFiltro;

    @FXML
    private TextField codiceText;

    @FXML
    private Button custom;

    @FXML
    private Button delete;

    @FXML
    private TableColumn<?, ?> edificioClm;

    @FXML
    private TextField edificioFiltro;

    @FXML
    private TextField edificioText;

    @FXML
    private Label errore;

    @FXML
    private TableColumn<?, ?> nomeClm;

    @FXML
    private TextField nomeFiltro;

    @FXML
    private TextField nomeText;

    @FXML
    private TableColumn<?, ?> pianoClm;

    @FXML
    private TextField pianoFiltro;

    @FXML
    private TextField pianoText;

    @FXML
    private Button reset;

    @FXML
    private TableColumn<?, ?> statoClm;

    @FXML
    private TableView<?> table;

    @FXML
    void aggiungiAula(ActionEvent event) {

    }

    @FXML
    void applicaFiltri(ActionEvent event) {

    }

    @FXML
    void modificaAula(ActionEvent event) {

    }

    @FXML
    void reset(ActionEvent event) {

    }

    @FXML
    void rimuoviAula(ActionEvent event) {

    }
    
    @FXML
    public void initialize() {
        
    }

}

