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
import model.Prenotazione;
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
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

/**
 * @file GestioneDocentiController.java
 * @brief Controller JavaFX per la gestione dei docenti (inserimento, modifica, eliminazione, ordinamento e filtraggio).
 */
public class GestioneDocentiController {
    private ArchivioStorage<Docente> storage = new FileBinarioStorage<>("docenti.dat");
    private ArchivioStorage<Prenotazione> storageP = new FileBinarioStorage<>("prenotazioni.dat");
    private Docente docenteVecchio;
    @FXML
    private Button add;

    @FXML
    private Button applica;
    @FXML
    private Button annulla;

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
    private ObservableList<Prenotazione> listP = FXCollections.observableArrayList();
    private ObservableList<Docente> listFiltrata = FXCollections.observableArrayList(); 
    
    
    
    /**
     * @brief Visualizza temporaneamente un messaggio di errore in rosso nell'apposita etichetta.
     * @param[in] testo Il messaggio di errore da mostrare all'utente.
     * @pre Il componente grafico errore deve essere inizializzato e configurato in SceneBuilder.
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
    
    private void aggiornaPrenotazioni(Docente vecchio, Docente nuovo){
        for (Prenotazione p : listP) {
        if (p.getDocente().equals(vecchio)) {
            p.setDocente(nuovo);
            }
        }
        storageP.salva(listP);
    }
    
    /**
     * @brief Valida i dati inseriti, aggiunge un nuovo docente alla lista, la ordina e aggiorna il salvataggio su file.
     * @param[in] Evento generato dal click sul pulsante Aggiungi.
     * @pre I campi di inserimento devono essere non vuoti.
     * @post Se l'email è valida e il docente non è già presente, viene aggiunto alla lista ordinata, salvato su file e i campi vengono svuotati.
     */
    @FXML
    void aggiungi(ActionEvent event) {
        String nome = nomeText.getText();
        String cognome = cognomeText.getText();
        String email = emailText.getText();
        if (!Docente.controllaEmail(email) || nome.isEmpty() || cognome.isEmpty()) {
            mostraErrore("Dati non Validi!");
            return;
        }
        Docente d = new Docente(nome,cognome,email);
        if(list.contains(d) && !d.equals(docenteVecchio)) {   //ignoro se sto modificando e quindi lascio la stessa email
            mostraErrore("Docente già presente!");
            return;
        }
        if (docenteVecchio != null) {
            list.remove(docenteVecchio);
            aggiornaPrenotazioni(docenteVecchio, d); // aggiorna le prenotazioni;
            docenteVecchio = null;
        }
        list.add(d);
        FXCollections.sort(list);
        resetFiltri(null);
        table.refresh();
        cognomeText.clear();
        nomeText.clear();
        emailText.clear();
        storage.salva(list);
}
    
    /**
     * @brief Annulla le modifiche che si volevo apportare
     * @param[in] Evento generato dal click sul pulsante.
     * @pre Devi aver selezionato un docente da modificare nella tabella
     * @post La tabella non viene modificata e il docente originale rimane in lista.
     */
    @FXML
    void annulla(ActionEvent event){
        table.getSelectionModel().clearSelection();
        docenteVecchio = null;
        cognomeText.clear();
        nomeText.clear();
        emailText.clear();
    }

    /**
     * @brief Filtra i docenti nella tabella in base a cognome, nome ed email inseriti nei campi di ricerca.
     * @param[in] Evento generato dal click sul pulsante Applica Filtri.
     * @pre La lista principale dei docenti deve essere inizializzata.
     * @post La tabella visualizza solo i docenti che soddisfano tutti i criteri inseriti (oppure l'intera lista se i filtri sono vuoti).
     */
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
        if(Docente.controllaMatch(nome,cognome,email, o)){
            listFiltrata.add(o);
        }
    }
    table.setItems(listFiltrata);
    }

    
    
    /**
     * @brief Modifica del docente selezionato direttamente sulla table.
     * @param[in] Evento generato dal click sul pulsante Modifica.
     * @pre Deve essere selezionato un docente nella tabella.
     * @post Se la modifica va a buon fine l'archivio su file viene aggiornato, altrimenti no.
     */
    @FXML
    void modifica(ActionEvent event) {
        docenteVecchio = table.getSelectionModel().getSelectedItem();
        cognomeText.setText(docenteVecchio.getCognome());
        nomeText.setText(docenteVecchio.getNome());
        emailText.setText(docenteVecchio.getEmail());
        //list.remove(docenteVecchio);
        resetFiltri(null);
        //storage.salva(list);
    }

    /**
     * @brief Azzera tutti i campi di filtro e ripristina la visualizzazione completa di tutti i docenti presenti in lista.
     * @param[in] event Evento generato dal click sul pulsante Reset (può essere null se invocato internamente).
     * @post I campi filtro sono svuotati e la tabella mostra tutti gli elementi in lista.
     */
    @FXML
    void resetFiltri(ActionEvent event) {
        table.setItems(list);
        listFiltrata.clear();
        cognomeFiltro.clear();
        nomeFiltro.clear();
        emailFiltro.clear();
    }

    /**
     * @brief Elimina definitivamente il docente selezionato nella tabella e aggiorna l'archivio.
     * @param[in] Evento generato dal click sul pulsante Elimina.
     * @pre Deve essere selezionato un docente nella tabella.
     * @post Il docente selezionato è rimosso dalla lista, i filtri sono azzerati e la lista viene aggiornata sul file.
     */
    @FXML
    void rimuovi(ActionEvent event) {
        Docente s = table.getSelectionModel().getSelectedItem();
        for (Prenotazione o : listP){
            if (o.getDocente().equals(s)){
                mostraErrore("Il docente ha delle prenotazioni!!!");
                return;
            }
        }
        list.remove(s);
        resetFiltri(null);
        storage.salva(list);
        return;  
    }
    
    /**
     * @brief Inizializza il controller caricando i docenti salvati, ordinandoli e configurando le colonne e i binding dei pulsanti.
     * @pre I componenti FXML devono essere stati trasferiti correttamente da SceneBuilder.
     * @post La tabella è popolata con i docenti ordinati e i pulsanti sono vincolati allo stato dei campi e della selezione.
     */
    @FXML
    public void initialize(){
        listP.addAll(storageP.carica());
        list.addAll(storage.carica());
        FXCollections.sort(list);         // elenco ordinato secondo la compareTo di Docente
        table.setItems(list);
        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));
        cognomeClm.setCellValueFactory(new PropertyValueFactory("cognome"));
        emailClm.setCellValueFactory(new PropertyValueFactory("email"));
        BooleanBinding ex = nomeText.textProperty().isEmpty().or(cognomeText.textProperty().isEmpty()).or(emailText.textProperty().isEmpty());
        add.disableProperty().bind(ex);
        custom.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        
        annulla.disableProperty().bind(
        table.getSelectionModel().selectedItemProperty().isNull()
        .and(nomeText.textProperty().isEmpty())
        .and(cognomeText.textProperty().isEmpty())
        .and(emailText.textProperty().isEmpty())
        );
        
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
    }

}

