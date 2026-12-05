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

