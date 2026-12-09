/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;
import model.*;
/**
 *
 * @author nicol
 */
/**
 * @file LeMiePrenotazioniController.java
 * @brief Controller JavaFX per la gestione delle prenotazioni singole e ricorrenti (modifica, eliminazione e filtraggio).
 */
public class LeMiePrenotazioniController {
    private ArchivioStorage<Prenotazione> storage = new FileBinarioStorage<>("prenotazioni.dat");
    private ArchivioStorage<Aula> storageAule = new FileBinarioStorage<>("aule.dat");
    private ArchivioStorage<Docente> storageDocenti = new FileBinarioStorage<>("docenti.dat");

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
    private ComboBox<TipoAttivitaEnum> filtroAttivita;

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
    private Button conferma;

    @FXML
    private TableView<Prenotazione> table;

    @FXML
    private ComboBox<TipoAttivitaEnum> tipoAttPick;

    @FXML
    private TableColumn<Prenotazione, TipoAttivitaEnum> tipoClm;
    private ObservableList<Prenotazione> prenotazioni = FXCollections.observableArrayList();
    private ObservableList<Prenotazione> prenotazioniFiltrate = FXCollections.observableArrayList();
    
    private String recuperoIdSerie;
    private LocalDate recuperoFineRicorrenza;    // recupero nel caso di modifiche di variabili in Prenotazione Ricorrente che non possono essere modificate 
    
    private PauseTransition pausaErrore;
    
    
    /**
     * @brief Visualizza temporaneamente un messaggio di errore in rosso nell'apposita etichetta.
     * @param[in] testo del messaggio di errore da mostrare all'utente.
     * @pre Il componente grafico errore deve essere inizializzato correttamente in SceneBuilder.
     * @post Il testo viene mostrato in rosso per 2 secondi e successivamente cancellato.
     */
    private void mostraErrore(String testo){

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
     * @brief Azzera le selezioni dei filtri di ricerca e ripristina la visualizzazione completa delle prenotazioni.
     * @param[in] Evento generato dal click sul pulsante Reset (null se invocato internamente).
     * @post I menu dei filtri sono deselezionati e la tabella mostra tutte le prenotazioni.
     */
    @FXML
    void resetFiltri(ActionEvent event) {
        filtroAula.setValue(null);
        filtroDocente.setValue(null);
        filtroAttivita.setValue(null);
        prenotazioniFiltrate.clear();
        table.setItems(prenotazioni);
    }
    /**
     * @brief Gestisce la selezione di un'aula nel menu a discesa di filtraggio.
     * @see aggiornaFiltri()
     */
    @FXML
    void filtraAula(ActionEvent event) {
    aggiornaFiltri();
    }
    /**
     * @brief Gestisce la selezione di un docente nel menu a discesa di filtraggio.
     * @see aggiornaFiltri()
     */
    @FXML
    void filtraDocente(ActionEvent event) {
    aggiornaFiltri();
    }
    /**
     * @brief Gestisce la selezione di un tipo di Attività nel menu a discesa di filtraggio.
     * @see aggiornaFiltri()
     */
    @FXML
    void filtraAttivita(ActionEvent event) {
    aggiornaFiltri();
    }
    /**
     * @brief Filtra le prenotazioni nella tabella combinando aula, docente e tipo di attività selezionati.
     * @pre Le ComboBox devono essere inizializzate.
     * @post La tabella visualizza solo le prenotazioni corrispondenti ai filtri attivi (oppure tutte se nessun filtro è selezionato).
     */
    private void aggiornaFiltri() {
    Aula aulaScelta = filtroAula.getValue();
    Docente docenteScelto = filtroDocente.getValue();
    TipoAttivitaEnum attivitaScelta = filtroAttivita.getValue();

    if (aulaScelta == null && docenteScelto == null && attivitaScelta == null) {
        table.setItems(prenotazioni);
        return;
    }

    prenotazioniFiltrate.clear();

    for (Prenotazione p : prenotazioni) {
        if(Prenotazione.controllaMatch(aulaScelta,docenteScelto,attivitaScelta,p))
            prenotazioniFiltrate.add(p);
    }
            
        /*boolean matchAula = (aulaScelta == null) || p.getAula().equals(aulaScelta);   ////////
        boolean matchDocente = (docenteScelto == null) || p.getDocente().equals(docenteScelto);
        boolean matchAttivita = (attivitaScelta == null) || p.getTipoAttivita().equals(attivitaScelta);

        if (matchAula && matchDocente && matchAttivita) {
            */

    table.setItems(prenotazioniFiltrate);
}
    
    /**
     * @brief Valida tutti i dati inseriti nel form, verifica l'assenza di conflitti e registra la nuova prenotazione (singola o ricorrente).
     * @see verifica(Prenotazione nuova) per ulteriori controlli di validità
     * @param[in] Evento generato dal click sul pulsante Conferma.
     * @pre Tutti i campi obbligatori del form devono essere compilati.
     * @post Se tutti i controlli di validità e assenza di conflitti hanno esito positivo, la prenotazione viene aggiunta alla lista, salvata su file e il form viene svuotato.
     */
    @FXML
    public void conferma(ActionEvent event){
        LocalDate dataScelta = data.getValue();
        LocalTime oraInizio = oraInizioBox.getValue();
        LocalTime oraFine = oraFineBox.getValue();
        String id = idText.getText().trim();
        Aula aulaScelta = aulaPick.getValue();
        Docente docenteScelto = docentePick.getValue();
        TipoAttivitaEnum tipoScelto = tipoAttPick.getValue();
        String denominazione = attivitaText.getText().trim();
        
        if (dataScelta.isBefore(LocalDate.now())) {
            mostraErrore("Data Non Valida");
            return;
        }
        if (!oraFine.isAfter(oraInizio)) {
            mostraErrore("Orario Non Valido");
            return;
        }
        int capienzaMinima = 0;
        try {
            capienzaMinima = Integer.parseInt(capMinText.getText().trim());
            if (capienzaMinima <= 0) {
                mostraErrore("Capienza deve essere > 0!");
                return;
            }
        } catch (NumberFormatException e) {
            mostraErrore("Capienza Non Valida");
            return;
        }
        if (!aulaScelta.isAttiva()) {
            mostraErrore("L'aula selezionata è disattiva!");
            return;
        }
        if (!(aulaScelta.soddisfaCapienza(capienzaMinima))) {
            mostraErrore("Capienza Aula insufficiente!");
            return;
        }
        
        Prenotazione nuova;
        if (recuperoIdSerie != null) {
        nuova = new PrenotazioneRicorrente(id, aulaScelta, docenteScelto, tipoScelto, denominazione, capienzaMinima, dataScelta, oraInizio, oraFine,false, recuperoIdSerie, recuperoFineRicorrenza);
        } else
            nuova = new Prenotazione(id, aulaScelta, docenteScelto, tipoScelto, denominazione, capienzaMinima, dataScelta, oraInizio, oraFine,false);
        
        
        
        if (!(verifica(nuova)))
            return;
        prenotazioni.add(nuova);
        FXCollections.sort(prenotazioni);
        recuperoIdSerie = null;
        recuperoFineRicorrenza = null;
        data.setValue(null);
        oraInizioBox.setValue(null);
        oraFineBox.setValue(null);
        idText.clear();
        capMinText.clear();
        aulaPick.setValue(null);
        docentePick.setValue(null);
        tipoAttPick.setValue(null);
        attivitaText.clear();
        resetFiltri(null);
        prenotazioniFiltrate.clear();
        storage.salva(prenotazioni); 
    }
    
    
    /**
     * @brief Controlla che la prenotazione modificata abbia ID univoco e non generi sovrapposizioni orarie per aula o docente.
     * @param[in] La prenotazione modificata da verificare rispetto a quelle già esistenti in archivio.
     * @post Nessuna modifica apportata; in caso di conflitto viene mostrato un messaggio di errore.
     * @return true se la prenotazione è univoca e non presenta sovrapposizioni, false altrimenti.
     */        
    private boolean verifica(Prenotazione nuova){
        if (prenotazioni.contains(nuova)) {
                mostraErrore("ID prenotazione già esistente!");
                return false;
        }
        for (Prenotazione p : prenotazioni) {
            boolean stessoGiorno = p.getData().equals(nuova.getData());
            boolean orariSovrapposti = nuova.getOraInizio().isBefore(p.getOraFine()) && nuova.getOraFine().isAfter(p.getOraInizio());
            if (stessoGiorno && orariSovrapposti){
                if (p.getAula().equals(nuova.getAula())) {
                    mostraErrore("Aula Già Occupata");
                    return false;
                }
                if (p.getDocente().equals(nuova.getDocente())){
                    mostraErrore("Docente Impegnato!");
                    return false;
                }
            } 
        }
        return true;
    }
    /**
     * @brief Elimina la singola prenotazione selezionata nella tabella e aggiorna il salvataggio su file.
     * @param[in] Evento generato dal click sul pulsante Elimina.
     * @pre Deve essere selezionata una prenotazione nella tabella.
     * @post La prenotazione selezionata viene rimossa dalla lista e il file binario viene aggiornato.
     */
    @FXML
    public void rimuovi(ActionEvent event){
        Prenotazione s = table.getSelectionModel().getSelectedItem();
        
        
        prenotazioni.remove(s);
        resetFiltri(null);
        prenotazioniFiltrate.clear();
        storage.salva(prenotazioni);
    }
    
    /**
     * @brief Carica i dati della prenotazione selezionata nel form per la modifica e la rimuove temporaneamente dalla lista.
     * @param[in] Evento generato dal click sul pulsante Modifica.
     * @pre Deve essere selezionata una prenotazione nella tabella.
     * @post I campi del form sono popolati con i dati della prenotazione (salvando eventuali attrbuti di ricorrenza per cui non ci sono addetti TextFiled),
     * la riga viene rimossa e il file viene aggiornato.
     */
   @FXML
    public void modifica(ActionEvent event){
        Prenotazione s = table.getSelectionModel().getSelectedItem();
        data.setValue(s.getData());
        idText.setText(s.getId());
        capMinText.setText(Integer.toString(s.getCapienzaMinima()));
        aulaPick.setValue(s.getAula());
        docentePick.setValue(s.getDocente());
        tipoAttPick.setValue(s.getTipoAttivita());
        attivitaText.setText(s.getDenominazione());
        oraInizioBox.setValue(s.getOraInizio());
        oraFineBox.setValue(s.getOraFine());
        if (s instanceof PrenotazioneRicorrente) {
        PrenotazioneRicorrente curr = (PrenotazioneRicorrente) s;
        recuperoIdSerie = curr.getIdSerie();
        recuperoFineRicorrenza = curr.getDataFine();
        } else {
        recuperoIdSerie = null;
        recuperoFineRicorrenza = null;
        }
        prenotazioniFiltrate.clear();
        prenotazioni.remove(s);
        resetFiltri(null);
        storage.salva(prenotazioni);
    }
    
    /**
     * @brief Elimina tutte le occorrenze appartenenti alla stessa serie ricorrente della prenotazione selezionata.
     * @param[in] Evento generato dal click sul pulsante Elimina Ricorrenze Future.
     * @pre Deve essere selezionata una PrenotazioneRicorrente nella tabella.
     * @post Tutte le prenotazioni con lo stesso idSerie vengono rimosse dalla lista e il file viene aggiornato.
     */
    @FXML
    public void eliminaFuture(ActionEvent event) {
    PrenotazioneRicorrente s = (PrenotazioneRicorrente) table.getSelectionModel().getSelectedItem();
    String idSel = s.getIdSerie();

    List<Prenotazione> daRimuovere = new ArrayList<>();

        for (Prenotazione c : prenotazioni) {
            if (c instanceof PrenotazioneRicorrente) {
                PrenotazioneRicorrente curr = (PrenotazioneRicorrente) c;
                if (curr.getIdSerie().equals(idSel))
                    daRimuovere.add(c);
            }
        }
        prenotazioni.removeAll(daRimuovere);
        resetFiltri(null);
        storage.salva(prenotazioni);
    }

    /**
     * @brief Inizializza il controller rimuovendo le prenotazioni scadute, popolando le ComboBox e la tabella e configurando listener(per il pulsante eliminaFuture) e binding.
     * @pre I componenti FXML devono essere stati iniettati e gestiti correttamente su SceneBuilder.
     * @post Le prenotazioni antecedenti alla data odierna sono rimosse, i menu a discesa e la tabella sono popolati e i pulsanti vincolati.
     */
    @FXML
    public void initialize(){
        prenotazioni.addAll(storage.carica());
            // elimino le vecchie prenotazioni che non servono oramai più
        boolean rimosse = prenotazioni.removeIf(p -> p.getData().isBefore(LocalDate.now()));
        if (rimosse) {
        storage.salva(prenotazioni);
        }
        // gestisco tutti i ComboBox
        ObservableList<Aula> listaAule = FXCollections.observableArrayList(storageAule.carica());
        aulaPick.setItems(listaAule);
        filtroAula.setItems(listaAule);
        ObservableList<Docente> listaDocenti = FXCollections.observableArrayList(storageDocenti.carica());
        docentePick.setItems(listaDocenti);
        filtroDocente.setItems(listaDocenti);
        ObservableList<TipoAttivitaEnum> tipi = FXCollections.observableArrayList(TipoAttivitaEnum.values());
        tipoAttPick.setItems(tipi);
        filtroAttivita.setItems(tipi);

        for (int ora = 8; ora <= 20; ora++) {
        oraInizioBox.getItems().add(LocalTime.of(ora, 00));
        oraFineBox.getItems().add(LocalTime.of(ora, 00));
        }
        FXCollections.sort(prenotazioni);
        table.setItems(prenotazioni);
        codiceClm.setCellValueFactory(new PropertyValueFactory("id"));
        dataClm.setCellValueFactory(new PropertyValueFactory("data"));
        inizioClm.setCellValueFactory(new PropertyValueFactory("oraInizio"));
        fineClm.setCellValueFactory(new PropertyValueFactory("oraFine"));
        aulaClm.setCellValueFactory(new PropertyValueFactory("aula"));
        docenteClm.setCellValueFactory(new PropertyValueFactory("docente"));
        tipoClm.setCellValueFactory(new PropertyValueFactory("tipoAttivita"));
        attivitaClm.setCellValueFactory(new PropertyValueFactory("denominazione"));
        capienzaClm.setCellValueFactory(new PropertyValueFactory("capienzaMinima"));
        
        BooleanBinding ex = data.valueProperty().isNull()
        .or(oraInizioBox.valueProperty().isNull())
        .or(oraFineBox.valueProperty().isNull())
        .or(idText.textProperty().isEmpty())
        .or(capMinText.textProperty().isEmpty())
        .or(aulaPick.valueProperty().isNull())
        .or(docentePick.valueProperty().isNull())
        .or(tipoAttPick.valueProperty().isNull())
        .or(attivitaText.textProperty().isEmpty());

        conferma.disableProperty().bind(ex);

        
        custom.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        eliminaFuture.setDisable(true);
        // creo Listener ogni volta che clicco una prenotazione dalla tableView per la gestione del bottone eliminaFuture
        table.getSelectionModel().selectedItemProperty().addListener((obs, vecchiaSelezione, nuovaSelezione) -> {
        if (nuovaSelezione != null && nuovaSelezione instanceof PrenotazioneRicorrente) {
        eliminaFuture.setDisable(false); //ATTIVA il bottone se è ricorrente
        } else {
        eliminaFuture.setDisable(true);
        }
        }); 
    }
}

   