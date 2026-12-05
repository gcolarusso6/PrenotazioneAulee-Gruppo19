/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;
import javafx.util.Duration;
import javafx.animation.PauseTransition;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Aula;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.ArchivioStorage;
import model.FileBinarioStorage;
/**
 *
 * @author nicol
 */
public class GestioneAuleController {
    private ArchivioStorage<Aula> storage = new FileBinarioStorage<>("aule.dat");


    @FXML
    private Button add;

    @FXML
    private Button applica;

    @FXML
    private TableColumn<Aula, Integer> capienzaClm;

    @FXML
    private TextField capienzaFiltro;

    @FXML
    private TextField capienzaText;

    @FXML
    private CheckBox checkAttiva;

    @FXML
    private TableColumn<Aula, String> codiceClm;

    @FXML
    private TextField codiceFiltro;

    @FXML
    private TextField codiceText;

    @FXML
    private Button custom;

    @FXML
    private Button delete;

    @FXML
    private TableColumn<Aula, String> edificioClm;

    @FXML
    private TextField edificioFiltro;

    @FXML
    private TextField edificioText;

    @FXML
    private Label errore;

    @FXML
    private TableColumn<Aula, String> nomeClm;

    @FXML
    private TextField nomeFiltro;

    @FXML
    private TextField nomeText;

    @FXML
    private TableColumn<Aula, String> pianoClm;

    @FXML
    private TextField pianoFiltro;

    @FXML
    private TextField pianoText;

    @FXML
    private Button reset;

    @FXML
    private TableColumn<Aula, String> statoClm;

    @FXML
    private TableView<Aula> table;
    private ObservableList<Aula> list = FXCollections.observableArrayList();
    private ObservableList<Aula> listFiltrata = FXCollections.observableArrayList();

    private PauseTransition pausaErrore;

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
    void aggiungiAula(ActionEvent event) {
        int capienza=0;
    try {
        capienza = Integer.parseInt(capienzaText.getText());
        if (capienza <= 0) {
            mostraErrore("La capienza deve essere maggiore di 0!");
            return;
        }
    } catch (NumberFormatException e) {
        mostraErrore("Inserisci un valore valido per la capienza!");
        return;
    }
    for (Aula a : list) {
        if (a.getCodice().equalsIgnoreCase(codiceText.getText())) { 
            mostraErrore("Esiste già un'aula con questo codice!");
            return;
        }
    }
        Aula c = new Aula(codiceText.getText(), nomeText.getText(), edificioText.getText(), pianoText.getText(), capienza , checkAttiva.isSelected());
        list.add(c);
        
        reset(null);
        codiceText.clear();
        nomeText.clear();
        pianoText.clear();
        capienzaText.clear();
        edificioText.clear();
        checkAttiva.setSelected(false);
        storage.salva(list);
    }

    @FXML
    void applicaFiltri(ActionEvent event) {
        String codice = codiceFiltro.getText();
        String nome = nomeFiltro.getText();
        String edificio=edificioFiltro.getText();
        String piano=pianoFiltro.getText();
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
    if (codice.isEmpty() && nome.isEmpty() && capienza.isEmpty() && edificio.isEmpty() && piano.isEmpty()) {
        table.setItems(list);
        return;
    }
    listFiltrata.clear();

    for (Aula aula : list) {
        boolean matchCodice = codice.isEmpty() || aula.getCodice().contains(codice);
        boolean matchNome = nome.isEmpty() || aula.getNome().contains(nome);
        boolean matchCapienza = capienza.isEmpty() || aula.getCapienza() >= capienzaMinima;
        boolean matchPiano = piano.isEmpty() || aula.getPiano().contains(piano);
        boolean matchEdificio = edificio.isEmpty() || aula.getEdificio().contains(edificio);

        if (matchCodice && matchNome && matchCapienza && matchEdificio && matchPiano) {  // chi è idoneo al match lo metto nella nuova lista
            listFiltrata.add(aula);
        }
    }
    table.setItems(listFiltrata);
    }

    @FXML
    void modificaAula(ActionEvent event) {
        Aula s = table.getSelectionModel().getSelectedItem();
        codiceText.setText(s.getCodice());
        nomeText.setText(s.getNome());
        pianoText.setText(s.getPiano());
        capienzaText.setText(Integer.toString(s.getCapienza()));
        edificioText.setText(s.getEdificio());
        checkAttiva.setSelected(s.isAttiva());
        list.remove(s);
        //applicaFiltri(null);
        reset(null);
        storage.salva(list);
        //listaFiltrata.remove(s);
    }

    @FXML
    void reset(ActionEvent event) {
        table.setItems(list);
        listFiltrata.clear();
        codiceFiltro.clear();
        nomeFiltro.clear();
        pianoFiltro.clear();
        edificioFiltro.clear();
        capienzaFiltro.clear();
    }

    @FXML
    void rimuoviAula(ActionEvent event) {
        Aula s = table.getSelectionModel().getSelectedItem();
        list.remove(s);
        reset(null);
        //applicaFiltri(null);
        storage.salva(list);
    }
    
    @FXML
    public void initialize() {
        list.addAll(storage.carica());
        table.setItems(list);
        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));
        codiceClm.setCellValueFactory(new PropertyValueFactory("codice"));
        edificioClm.setCellValueFactory(new PropertyValueFactory("edificio"));
        pianoClm.setCellValueFactory(new PropertyValueFactory("piano"));
        capienzaClm.setCellValueFactory(new PropertyValueFactory("capienza"));
        //statoClm.setCellValueFactory(new PropertyValueFactory("attiva"));
        statoClm.setCellValueFactory(r -> {
        boolean att = r.getValue().isAttiva();
        return new SimpleStringProperty(att ? "Disattiva" : "Attiva");
        });

        BooleanBinding ex = nomeText.textProperty().isEmpty()
        .or(codiceText.textProperty().isEmpty()).or(capienzaText.textProperty().isEmpty())
        .or(pianoText.textProperty().isEmpty()).or(edificioText.textProperty().isEmpty());
        add.disableProperty().bind(ex);
        custom.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
    }

}

