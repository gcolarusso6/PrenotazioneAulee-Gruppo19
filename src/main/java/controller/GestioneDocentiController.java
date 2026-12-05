/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;
import javafx.animation.PauseTransition;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Docente;
import model.ArchivioStorage;
import model.FileBinarioStorage;

/**
 *
 * @author nicol
 */
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

public class GestioneDocentiController {
    private ArchivioStorage<Docente> storage = new FileBinarioStorage<>("docenti.dat");
    @FXML
    private Button add;

    @FXML
    private Button applica;

    @FXML
    private TableColumn<Docente, String> cognomeClm;

    @FXML
    private TextField cognomeFiltro;

    @FXML
    private TextField cognomeText;

    @FXML
    private Button custom;

    @FXML
    private Button delete;

    @FXML
    private TableColumn<Docente, String> emailClm;

    @FXML
    private TextField emailFiltro;

    @FXML
    private TextField emailText;

    @FXML
    private Label errore;

    @FXML
    private TableColumn<Docente, String> nomeClm;

    @FXML
    private TextField nomeFiltro;

    @FXML
    private TextField nomeText;

    @FXML
    private Button reset;
    private PauseTransition pausaErrore;

    @FXML
    private TableView<Docente> table;
    private ObservableList<Docente> list = FXCollections.observableArrayList();
    private ObservableList<Docente> listFiltrata = FXCollections.observableArrayList(); 
    
    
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
    void aggiungi(ActionEvent event) {
        
        if (!emailText.getText().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}")){  // verifica che sia un email (sequenza di caratteri + @ + sequenza di caratteri e dominio)
            mostraErrore("Email non Valida!");
            return;
        }
        Docente d = new Docente(nomeText.getText(), cognomeText.getText(), emailText.getText());
        if (list.contains(d)) {
        mostraErrore("Docente già presente!");
        return;
    }
        list.add(d);
        FXCollections.sort(list);
        resetFiltri(null);
        cognomeText.clear();
        nomeText.clear();
        emailText.clear();
        storage.salva(list);
}

    @FXML
    void applicaFiltri(ActionEvent event) {
        String cognome = cognomeFiltro.getText();
        String nome = nomeFiltro.getText();
        String email=emailFiltro.getText();
    if (cognome.isEmpty() && nome.isEmpty() && email.isEmpty()) {
        table.setItems(list);
        return;
    }
    listFiltrata.clear();

    for (Docente o : list) {
        boolean matchCognome = cognome.isEmpty() || o.getCognome().contains(cognome);
        boolean matchNome = nome.isEmpty() || o.getNome().contains(nome);
        boolean matchEmail = email.isEmpty() || o.getEmail().contains(email);
        if (matchCognome && matchNome && matchEmail) {  // chi è idoneo al match lo metto nella nuova lista
            listFiltrata.add(o);
        }
    }
    table.setItems(listFiltrata);
    }

    @FXML
    void modifica(ActionEvent event) {
        Docente s = table.getSelectionModel().getSelectedItem();
        cognomeText.setText(s.getCognome());
        nomeText.setText(s.getNome());
        emailText.setText(s.getEmail());
        list.remove(s);
        //applicaFiltri(null);
        resetFiltri(null);
        storage.salva(list);
    }

    @FXML
    void resetFiltri(ActionEvent event) {
        table.setItems(list);
        listFiltrata.clear();
        cognomeFiltro.clear();
        nomeFiltro.clear();
        emailFiltro.clear();
    }

    @FXML
    void rimuovi(ActionEvent event) {
        Docente s = table.getSelectionModel().getSelectedItem();
        list.remove(s);
        resetFiltri(null);
        //applicaFiltri(null);
        storage.salva(list);
    }
    @FXML
    public void initialize(){
        list.addAll(storage.carica());
        FXCollections.sort(list);         // elenco ordinato secondo la compareTo di Docente
        table.setItems(list);
        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));
        cognomeClm.setCellValueFactory(new PropertyValueFactory("cognome"));
        emailClm.setCellValueFactory(new PropertyValueFactory("email"));
        BooleanBinding ex = nomeText.textProperty().isEmpty().or(cognomeText.textProperty().isEmpty()).or(emailText.textProperty().isEmpty());
        add.disableProperty().bind(ex);
        custom.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
    }

}

