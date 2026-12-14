/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;
import java.util.Iterator;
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
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import model.ArchivioStorage;
import model.FileBinarioStorage;
import model.Prenotazione;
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
    private ArchivioStorage<Prenotazione> storageP = new FileBinarioStorage<>("daRiallocare.dat");
    private ArchivioStorage<Prenotazione> storagePren = new FileBinarioStorage<>("prenotazioni.dat");
    private Aula vecchiaAula;
    @FXML
    private Button add;

    @FXML
    private Button applica;
    @FXML
    private Button annulla;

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
    private ObservableList<Prenotazione> daRiallocare = FXCollections.observableArrayList();
    private ObservableList<Prenotazione> prenotazioni = FXCollections.observableArrayList();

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
    public void aggiornaPrenotazioni(Aula vecchia, Aula nuova) {
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione p = it.next();
            if (p.getAula().equals(vecchia)) {
                p.setAula(nuova);
                if (!nuova.soddisfaCapienza(p.getCapienzaMinima())) {    // se modifico la capienza e non soddisfa più va nelle DaRiallocare
                    daRiallocare.add(p);
                    it.remove();
                    }
                }
            }

        for (Prenotazione p : daRiallocare) {
            if (p.getAula().equals(vecchia)) {
                p.setAula(nuova);
            }
        }
    storageP.salva(daRiallocare);
    storagePren.salva(prenotazioni);
}


    /**
     * @brief Valida i dati inseriti, aggiunge una nuova aula alla lista e aggiorna il salvataggio su file.
     * @param[in] Evento generato dal click sul pulsante Aggiungi.
     * @pre I campi di input devono essere non vuoti.
     * @post Se la capienza è un intero positivo e il codice aula non è duplicato, l'aula viene aggiunta alla lista, salvata su file e i campi vengono svuotati.
     */
    @FXML
    void aggiungiAula(ActionEvent event) {
        int capo = 0;
        try{
            capo = Aula.verificaCapienza(capienzaText.getText());
            if(capo == -1){
                mostraErrore("La capienza deve essere maggiore di 0!");
                return;
            }
        }
         catch (NumberFormatException e) {
            mostraErrore("Capienza Non Valida");
            return;
        }
        Aula c = new Aula(codiceText.getText(), nomeText.getText(), edificioText.getText(), pianoText.getText(), capo, !(checkAttiva.isSelected()));
        if (list.contains(c) && !c.equals(vecchiaAula)){
            mostraErrore("Codice Aula già esistente");
            return;
        }
        if(vecchiaAula!=null){
            list.remove(vecchiaAula);
            aggiornaPrenotazioni(vecchiaAula,c);
            vecchiaAula=null;
        }
        list.add(c); 
    if (!c.isAttiva()) { // se disattivo metto nelle prenotazioni Da Riallocare
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione o = it.next();
            if (o.getAula().equals(c)) {
                it.remove();          // rimuove dalla lista prenotazioni
                daRiallocare.add(o);  // aggiunge alla lista da riallocare
            }
    }
    } else { // se la riattivo rimetto le sue prenotazioni da daRiallocare a prenotazioni se la capienza è corretta
    Iterator<Prenotazione> it = daRiallocare.iterator();
    while (it.hasNext()) {
        Prenotazione o = it.next();
        if (o.getAula().equals(c) && c.soddisfaCapienza(o.getCapienzaMinima())) {
            it.remove();          // rimuove dalla lista da riallocare
            o.setAula(c);         // aggiorna l'aula nel caso siano cambiati nome/capienza
            prenotazioni.add(o);  // rimette nella lista prenotazioni
        }
    }
}
        storagePren.salva(prenotazioni);
        storageP.salva(daRiallocare);
        reset(null);
        table.refresh();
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
        if (!capienza.isEmpty()) {
        try{
            capienzaMinima=Aula.verificaCapienzaMinima(capienzaFiltro.getText());
            if (capienzaMinima==-1){
            mostraErrore("La capienza deve essere positiva");
            return;
            }
        }
         catch (NumberFormatException e) {
            mostraErrore("Capienza Non Valida");
            return;
            }
        }
    if (codice.isEmpty() && nome.isEmpty() && capienza.isEmpty() && edificio.isEmpty() && piano.isEmpty()) {
        table.setItems(list);
        return;
    }
    listFiltrata.clear();

    for (Aula aula : list) {
        if(Aula.match(codice,nome,piano,edificio,capienza,aula))
            listFiltrata.add(aula);
        }
    table.setItems(listFiltrata);
}
    
    
    /**
     * @brief Prepara la modifica dell'aula selezionata caricandone i dati nei campi di input.
     * @param[in] Evento generato dal click sul pulsante Modifica.
     * @pre Deve essere selezionata un'aula nella tabella.
     * @post * @post I campi di input contengono i dati dell'aula selezionata, pronta per essere sovrascritta alla conferma.
     */

    @FXML
    void modificaAula(ActionEvent event) {
        vecchiaAula = table.getSelectionModel().getSelectedItem();
        codiceText.setText(vecchiaAula.getCodice());
        nomeText.setText(vecchiaAula.getNome());
        pianoText.setText(vecchiaAula.getPiano());
        capienzaText.setText(Integer.toString(vecchiaAula.getCapienza()));
        edificioText.setText(vecchiaAula.getEdificio());
        checkAttiva.setSelected(!(vecchiaAula.isAttiva()));
        reset(null);
    }
    /**
     * @brief Annulla le modifiche che si volevo apportare
     * @param[in] Evento generato dal click sul pulsante.
     * @pre Devi aver selezionato un'aula da modificare nella tabella
     * @post La tabella non viene modificata e l'aula originale rimane in lista.
     */
    @FXML
    void annulla(ActionEvent event) {
        table.getSelectionModel().clearSelection();
        vecchiaAula=null;
        codiceText.clear();
        nomeText.clear();
        pianoText.clear();
        capienzaText.clear();
        edificioText.clear();
        checkAttiva.setSelected(false);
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
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()) {
        Prenotazione o = it.next();
        if (o.getAula().equals(s)) {
            it.remove();          // rimuove dalla lista prenotazioni
            daRiallocare.add(o);  // aggiunge alla lista da riallocare
        }
    }
        list.remove(s);
        reset(null);
        storage.salva(list);
        storageP.salva(daRiallocare);
        storagePren.salva(prenotazioni);
    }
    
    /**
     * @brief Inizializza il controller caricando le aule salvate, configurando le colonne della tabella e i binding dei pulsanti.
     * @pre I componenti FXML devono essere stati iniettati e gestiti correttamente in SceneBuilder.
     * @post La tabella è popolata con le aule caricate da storage e i pulsanti sono vincolati allo stato dei campi e della selezione.
     */
    
    @FXML
    public void initialize() {
        prenotazioni.addAll(storagePren.carica());  // carico le prenotazioni
        daRiallocare.addAll(storageP.carica());     // carico le daRiallocare
        list.addAll(storage.carica());
        table.setItems(list);
        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));
        codiceClm.setCellValueFactory(new PropertyValueFactory("codice"));
        edificioClm.setCellValueFactory(new PropertyValueFactory("edificio"));
        pianoClm.setCellValueFactory(new PropertyValueFactory("piano"));
        capienzaClm.setCellValueFactory(new PropertyValueFactory("capienza"));
        
        //nel textField "capienza" posso inserire solo Interi
        capienzaText.setTextFormatter(new TextFormatter<>(change ->
            change.getControlNewText().matches("\\d*") ? change : null
        ));
        capienzaFiltro.setTextFormatter(new TextFormatter<>(change ->
            change.getControlNewText().matches("\\d*") ? change : null
        ));
        
        //statoClm.setCellValueFactory(new PropertyValueFactory("attiva"));
        statoClm.setCellValueFactory(r -> {
        boolean att = r.getValue().isAttiva();    // controllo se la singola Aula è attiva o meno
        return new SimpleStringProperty(att ? "Attiva" : "Disattiva");
        });
        
        //nel textField "capienza" posso inserire solo Interi
        /*capienzaText.setTextFormatter(new TextFormatter<>(change ->
            change.getControlNewText().matches("\\d*") ? change : null
        ));
        capienzaFiltro.setTextFormatter(new TextFormatter<>(change ->
            change.getControlNewText().matches("\\d*") ? change : null
        ));
        ));*/
        
        annulla.disableProperty().bind(
        table.getSelectionModel().selectedItemProperty().isNull()
        .and(nomeText.textProperty().isEmpty())
        .and(codiceText.textProperty().isEmpty())
        .and(capienzaText.textProperty().isEmpty())
        .and(edificioText.textProperty().isEmpty())
        .and(pianoText.textProperty().isEmpty())
        );

        BooleanBinding ex = nomeText.textProperty().isEmpty()
        .or(codiceText.textProperty().isEmpty()).or(capienzaText.textProperty().isEmpty())
        .or(pianoText.textProperty().isEmpty()).or(edificioText.textProperty().isEmpty());
        add.disableProperty().bind(ex);
        custom.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
    }

}

