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
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.Priority;

import model.Docente;
import model.Prenotazione;
/**
 *
 * @author noemi
 */
public class CalendarioDocentiController {

    @FXML
    private ComboBox<Docente> docenteCombo;

    @FXML
    private Button settimanaPrecedenteBtn;

    @FXML
    private Button settimanaSuccessivaBtn;

    @FXML
    private Label settimanaLabel;

    @FXML
    private Label statoLabel;

    @FXML
    private GridPane calendarioGrid;

    @FXML
    void selezionaDocente(ActionEvent event) {

    }

    @FXML
    void settimanaPrecedente(ActionEvent event) {

    }

    @FXML
    void settimanaSuccessiva(ActionEvent event) {

    }
    /**
     * @brief Costruisce la griglia del calendario settimanale.
     *
     * Pulisce la griglia esistente, imposta colonne e righe, crea
     * le intestazioni dei giorni e genera le celle dalle 09:00 alle 17:00.
     */

    private void creaCalendario() {

        calendarioGrid.getChildren().clear();
        calendarioGrid.getColumnConstraints().clear();
        calendarioGrid.getRowConstraints().clear();

        String[] giorni = {
            "Orario",
            "Lunedì",
            "Martedì",
            "Mercoledì",
            "Giovedì",
            "Venerdì"
        };

        for (int i = 0; i < 6; i++) {

            ColumnConstraints colonna = new ColumnConstraints();

            colonna.setPercentWidth(100.0 / 6);
            colonna.setHgrow(Priority.ALWAYS);

            calendarioGrid.getColumnConstraints().add(colonna);
        }

        for (int i = 0; i < giorni.length; i++) {

            Label intestazione = new Label(giorni[i]);

            intestazione.setMaxWidth(Double.MAX_VALUE);

            intestazione.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-padding: 10;" +
                "-fx-alignment: center;" +
                "-fx-background-color: lightgray;"
            );

            calendarioGrid.add(intestazione, i, 0);
        }

        for (int ora = 9; ora <= 17; ora++) {

            int riga = ora - 8;

            Label orario = new Label(
                String.format("%02d:00", ora)
            );

            calendarioGrid.add(orario, 0, riga);

            for (int colonna = 1; colonna <= 5; colonna++) {

                Label cella = new Label("");

                cella.setMaxSize(
                    Double.MAX_VALUE,
                    Double.MAX_VALUE
                );

                cella.setStyle(
                    "-fx-border-color: lightgray;" +
                    "-fx-padding: 15;"
                );

                calendarioGrid.add(cella, colonna, riga);
            }
        }

        for (int i = 0; i < 10; i++) {

            RowConstraints riga = new RowConstraints();

            riga.setPercentHeight(10);
            riga.setVgrow(Priority.ALWAYS);

            calendarioGrid.getRowConstraints().add(riga);
        }
    }
    /**
     * @brief Inizializza il controller del calendario docenti.
     *
     * Genera la griglia settimanale all'apertura della vista.
     */

    @FXML
    public void initialize() {

        creaCalendario();

    }
}

import model.Docente;
import model.Prenotazione;
/**
 *
 * @author noemi
 */
public class CalendarioDocentiController {
    
    @FXML 
    private ComboBox<Docente> docenteCombo;
    
    @FXML
    private Button settimanaPrecendeteBtn;
    
    @FXML
    private Button settimanaSuccessivaBtn;
    
    @FXML
    private Label settimanaLabel;
    
    @FXML
    private Label statoLabel;
    
    @FXML
    void selezionaDocente(ActionEvent event){
        
    }
    
    @FXML
    void settimanaPrecendente(ActionEvent event){
        
    }
    
    @FXML
    void settimanaSuccessiva(ActionEvent event){
        
    }
    
    @FXML
    public void initialize(){
        
    }
}

