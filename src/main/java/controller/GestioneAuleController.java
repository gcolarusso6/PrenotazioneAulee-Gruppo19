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

/**
 * @file GestioneAuleController.java
 * @brief Controller JavaFX per la gestione delle aule (inserimento, modifica, eliminazione e filtraggio).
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

    /**
     * @brief Valida i dati inseriti, aggiunge una nuova aula alla lista e aggiorna il salvataggio su file.
     * @param[in] Evento generato dal click sul pulsante Aggiungi.
     * @pre I campi di input devono essere non vuoti.
     * @post Se la capienza è un intero positivo e il codice aula non è duplicato, l'aula viene aggiunta alla lista, salvata su file e i campi vengono svuotati.
     */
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
        mostraErrore("Capienza Non Valida");
        return;
    }
        Aula c = new Aula(codiceText.getText(), nomeText.getText(), edificioText.getText(), pianoText.getText(), capienza , !(checkAttiva.isSelected()));
        if (list.contains(c)){
            mostraErrore("Codice Aula già esistente");
            return;
        }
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
    
    
    /**
     * @brief Filtra le aule nella tabella in base agli attributi inseriti nei campi di ricerca.
     * @param[in] Evento generato dal click sul pulsante Applica Filtri.
     * @pre La lista principale delle aule deve essere inizializzata.
     * @post La tabella visualizza solo le aule che soddisfano tutti i criteri di filtro inseriti (oppure l'intera lista se i filtri sono vuoti o non validi).
     */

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
    
    
    /**
     * @brief Prepara la modifica dell'aula selezionata caricandone i dati nei campi di input e rimuovendola temporaneamente dalla lista.
     * @param[in] Evento generato dal click sul pulsante Modifica.
     * @pre Deve essere selezionata un'aula nella tabella.
     * @post I campi di input contengono i dati dell'aula selezionata, l'aula viene rimossa dalla lista e l'archivio su file viene aggiornato.
     */

    @FXML
    void modificaAula(ActionEvent event) {
        Aula s = table.getSelectionModel().getSelectedItem();
        codiceText.setText(s.getCodice());
        nomeText.setText(s.getNome());
        pianoText.setText(s.getPiano());
        capienzaText.setText(Integer.toString(s.getCapienza()));
        edificioText.setText(s.getEdificio());
        checkAttiva.setSelected(!(s.isAttiva()));
        list.remove(s);
        //applicaFiltri(null);
        reset(null);
        storage.salva(list);
        //listaFiltrata.remove(s);
    }

     /**
     * @brief Azzera tutti i campi di filtro e ripristina la visualizzazione completa delle aule nella tabella.
     * @param[in] Evento generato dal click sul pulsante Reset (viene usato null se vogliamo attivarlo internamente).
     * @post I campi filtro sono svuotati e la tabella mostra tutte le aule presenti.
     */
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

    
    /**
     * @brief Elimina definitivamente l'aula selezionata nella tabella e aggiorna l'archivio.
     * @param[in] Evento generato dal click sul pulsante Elimina.
     * @pre Deve essere selezionata un'aula nella tabella.
     * @post L'aula selezionata è rimossa dalla lista e la lista aggiornata è salvata su file.
     */
    @FXML
    void rimuoviAula(ActionEvent event) {
        Aula s = table.getSelectionModel().getSelectedItem();
        list.remove(s);
        reset(null);
        //applicaFiltri(null);
        storage.salva(list);
    }
    
    /**
     * @brief Inizializza il controller caricando le aule salvate, configurando le colonne della tabella e i binding dei pulsanti.
     * @pre I componenti FXML devono essere stati iniettati e gestiti correttamente in SceneBuilder.
     * @post La tabella è popolata con le aule caricate da storage e i pulsanti sono vincolati allo stato dei campi e della selezione.
     */
    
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
        boolean att = r.getValue().isAttiva();    // controllo se la singola Aula è attiva o meno
        return new SimpleStringProperty(att ? "Attiva" : "Disattiva");
        });

        BooleanBinding ex = nomeText.textProperty().isEmpty()
        .or(codiceText.textProperty().isEmpty()).or(capienzaText.textProperty().isEmpty())
        .or(pianoText.textProperty().isEmpty()).or(edificioText.textProperty().isEmpty());
        add.disableProperty().bind(ex);
        custom.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
    }

}

