/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.util.UUID;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import model.ArchivioStorage;
import model.Aula;
import model.Docente;
import model.FileBinarioStorage;
import model.Prenotazione;
import model.PrenotazioneRicorrente;
import model.TipoAttivitaEnum;
import javafx.util.Duration;

/**
 * FXML Controller class
 *
 * @author giuse
 */
public class CreazionePrenotazioneViewController implements Initializable {

    @FXML
    private DatePicker dpFiltraData;
    @FXML
    private ComboBox<LocalTime> cbOraInizio;
    @FXML
    private ComboBox<LocalTime> cbOraFine;
    @FXML
    private TextField txtFiltraCapienzaMinima;
    @FXML
    private ComboBox<Aula> cbAula;
    @FXML
    private ComboBox<Docente> cbDocente;
    @FXML
    private ComboBox<TipoAttivitaEnum> cbAttivita;
    @FXML
    private TextField txtNomeAttivita;
    @FXML
    private CheckBox chbRicorrenza;
    @FXML
    private DatePicker dpFineRicorrenza;
    @FXML
    private Label lblAlert;

    @FXML
    private TableView<Prenotazione> tvAule;
    @FXML
    private TableColumn<Prenotazione, LocalDate> colData;
    @FXML
    private TableColumn<Prenotazione, LocalTime> ColOraInizio;
    @FXML
    private TableColumn<Prenotazione, LocalTime> colOraFine;
    @FXML
    private TableColumn<Prenotazione, Integer> colCapienza;
    @FXML
    private TableColumn<Prenotazione, Aula> ColAula;
    @FXML
    private TableColumn<Prenotazione, Docente> colDocente;
    @FXML
    private TableColumn<Prenotazione, TipoAttivitaEnum> colTipoAttivita;
    @FXML
    private TableColumn<Prenotazione, String> colDenominazioneAttivita;

    /// carico dalla memoria
    private final ArchivioStorage<Aula> storageAule = new FileBinarioStorage<>("aule.dat");
    private final ArchivioStorage<Docente> storageDocenti = new FileBinarioStorage<>("docenti.dat");
    private final ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");

    private List<Aula> elencoAule = new ArrayList<>();
    private List<Prenotazione> prenotazioni = new ArrayList<>();
    
    private PauseTransition pausaErrore;

    /**
    * @brief Configura le colonne della TableView, imposta i tipi di attività, gestisce il
    * binding e il listener per la ricorrenza settimanale, carica da file binario
    * aule, prenotazioni e docenti e popola la tabella delle prenotazioni e le ComboBox.
    */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        /// popolamento della tabella
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));
        ColOraInizio.setCellValueFactory(new PropertyValueFactory<>("oraInizio"));
        colOraFine.setCellValueFactory(new PropertyValueFactory<>("oraFine"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienzaMinima"));
        ColAula.setCellValueFactory(new PropertyValueFactory<>("aula"));
        colDocente.setCellValueFactory(new PropertyValueFactory<>("docente"));
        colTipoAttivita.setCellValueFactory(new PropertyValueFactory<>("tipoAttivita"));
        colDenominazioneAttivita.setCellValueFactory(new PropertyValueFactory<>("denominazione"));
        
        popolaOrari();
        cbAttivita.getItems().setAll(TipoAttivitaEnum.values());

        //nel textField "capienza" posso inserire solo Interi
        txtFiltraCapienzaMinima.setTextFormatter(new TextFormatter<>(change ->
            change.getControlNewText().matches("\\d*") ? change : null
        ));
        
        /// se non checko "ricorrente", non si può impostare la data di fine ricorrenza
        dpFineRicorrenza.disableProperty().bind(chbRicorrenza.selectedProperty().not());

        /// se rimuovo il tick da checkbox svuota il campo della data
        chbRicorrenza.selectedProperty().addListener((obs, oldVal, isSelected) -> {
            if (!isSelected) {
                dpFineRicorrenza.setValue(null);
            }
        });

        /// caricamento dai file
        this.elencoAule = storageAule.carica();
        this.prenotazioni = storagePrenotazioni.carica();
        
        tvAule.getItems().setAll(this.prenotazioni);
        cbDocente.getItems().setAll(storageDocenti.carica());
        caricaAuleAttive();
    }

    /**
     * @brief Applica i filtri di ricerca all'elenco delle aule disponibili.
     *
     * @param event Evento generato dalla pressione del pulsante di applicazione filtri
     */
    @FXML
    private void handleApplicaFiltri(ActionEvent event) {
        lblAlert.setText("");

        /// prendo i dati dei filtri
        LocalDate data = dpFiltraData.getValue();
        LocalTime inizio = cbOraInizio.getValue();
        LocalTime fine = cbOraFine.getValue();

        String capienza = txtFiltraCapienzaMinima.getText().trim();
        int capienzaMin = 0;
        if (!capienza.isEmpty()) {
            try {
                capienzaMin = Aula.verificaCapienzaMinima(capienza);
                if (capienzaMin == -1) {
                    mostraErrore("La capienza deve essere positiva");
                    return;
                }
            } catch (NumberFormatException e) {
                mostraErrore("Capienza Non Valida");
                return;
            }
        }

        boolean filtraPerOrario = (data != null || inizio != null || fine != null);
        
        if (filtraPerOrario) {
            if (data == null || inizio == null || fine == null) {
                mostraErrore("seleziona data, ora di inizio e ora di fine.");
                return;
            }
            if (!inizio.isBefore(fine)) {
                mostraErrore("L'orario di inizio deve precedere quello di fine.");
                return;
            }
        }

        /// Applicazione filtri tramite il model
        List<Aula> risultato = Prenotazione.filtraAuleDisponibili(
                elencoAule, prenotazioni, capienzaMin, data, inizio, fine, filtraPerOrario);

        /// aggiorna le aule filtrate
        cbAula.getItems().setAll(risultato);
        cbAula.setValue(null);

        if (risultato.isEmpty()) {
            mostraErrore("Nessuna aula disponibile con i criteri selezionati.");
        }
    }

    /**
     * @brief Azzera tutti i filtri di ricerca e ripristina l'elenco completo delle aule attive.
     *
     * @param event Evento generato dalla pressione del pulsante di azzeramento filtri.
     */
    @FXML
    private void handleAzzeraFiltri(ActionEvent event) {
        dpFiltraData.setValue(null);
        cbOraInizio.setValue(null);
        cbOraFine.setValue(null);
        txtFiltraCapienzaMinima.clear();
        lblAlert.setText("");
        cbAula.setValue(null);
        caricaAuleAttive();
    }

    /**
     * @brief Valida i dati del form e registra una nuova prenotazione singola o ricorrente.
     *
     * @param event Evento generato dalla pressione del pulsante di conferma prenotazione.
     */
    @FXML
    private void handleConfermaPrenotazione(ActionEvent event) {
        /// controllo aula valida
        Aula aulaSelezionata = cbAula.getValue();
        if (aulaSelezionata == null) {
            mostraErrore("Seleziona un'aula dal menu a tendina.");
            return;
        }
        if (!aulaSelezionata.isAttiva()) {
            mostraErrore("L'aula selezionata non è attiva.");
            return;
        }

        /// controllo data, ora e fine
        LocalDate dataInizio = dpFiltraData.getValue();
        LocalTime inizio = cbOraInizio.getValue();
        LocalTime fine = cbOraFine.getValue();
        if (dataInizio == null || inizio == null || fine == null || !inizio.isBefore(fine)) {
            mostraErrore("Specifica data e fascia oraria valide.");
            return;
        }
        if (LocalDateTime.of(dataInizio, inizio).isBefore(LocalDateTime.now())) {
            mostraErrore("Non è possibile prenotare in una data o orario già passati.");
            return;
        }

        /// controllo docente, tipo attivita e nome
        Docente docente = cbDocente.getValue();
        TipoAttivitaEnum tipo = cbAttivita.getValue();
        String denominazione = txtNomeAttivita.getText().trim();
        if (docente == null || tipo == null || denominazione.isEmpty()) {
            mostraErrore("Compila docente, tipo di attività e denominazione.");
            return;
        }

        String capienza = txtFiltraCapienzaMinima.getText().trim();
        int capienzaMin = 0;
        if (!capienza.isEmpty()) {
            try {
                capienzaMin = Aula.verificaCapienzaMinima(capienza);
                if (capienzaMin == -1) {
                    mostraErrore("La capienza deve essere positiva");
                    return;
                }
            } catch (NumberFormatException e) {
                mostraErrore("Capienza Non Valida");
                return;
            }
        }
            //uso la funzione dal model
        if (!aulaSelezionata.soddisfaCapienza(capienzaMin)) {
            mostraErrore("L'aula selezionata ha una capienza inferiore a quella minima richiesta.");
            return;
        }

        /// controllo che tipo di prenotazione è (normale o ricorrente)
        List<LocalDate> dateDaPrenotare = new ArrayList<>();
        LocalDate dataFine = null;
        
        if (chbRicorrenza.isSelected()) {
            dataFine = dpFineRicorrenza.getValue();
            dateDaPrenotare = PrenotazioneRicorrente.generaDateSettimanali(dataInizio, dataFine);
            if (dateDaPrenotare.isEmpty()) {
                mostraErrore("La data di fine ricorrenza deve essere uguale o successiva alla data iniziale.");
                return;
            }
        } else {
            dateDaPrenotare.add(dataInizio);
        }

        for (LocalDate d : dateDaPrenotare) {
            if (!Prenotazione.isAulaLibera(prenotazioni, aulaSelezionata, d, inizio, fine)) {
                mostraErrore("Conflitto: aula già occupata in data " + d + ".");
                return;
            }
            if (!Prenotazione.isDocenteLibero(prenotazioni, docente, d, inizio, fine)) {
                mostraErrore("Conflitto: il docente è già impegnato in un'altra aula in data " + d + ".");
                return;
            }
        }

        String idSerie = chbRicorrenza.isSelected() ? UUID.randomUUID().toString() : null;
        for (LocalDate d : dateDaPrenotare) {
            String id = UUID.randomUUID().toString();
            Prenotazione p;
            if (chbRicorrenza.isSelected()) {
                p = new PrenotazioneRicorrente(id, aulaSelezionata, docente, tipo, denominazione,
                        capienzaMin, d, inizio, fine, false, idSerie, dataFine);
            } else {
                p = new Prenotazione(id, aulaSelezionata, docente, tipo, denominazione,
                        capienzaMin, d, inizio, fine, false);
            }
            prenotazioni.add(p);
        }

        /// salvataggio su file
        if (storagePrenotazioni.salva(prenotazioni) == null) {
            mostraErrore("Errore durante il salvataggio delle prenotazioni su file.");
            return;
        }
        tvAule.getItems().setAll(prenotazioni);
        pulisciForm();
        mostraSuccesso("Prenotazione registrata (" + dateDaPrenotare.size() + " occorrenza/e).");
    }

    /// Inizio metodi di utilita' interni

    /**
     * @brief Carica tutte le aule attive senza filtri.
     */
    private void caricaAuleAttive() {
        cbAula.getItems().setAll(Aula.filtraAttive(elencoAule));
    }

    /**
     * @brief Ripristina tutti i campi del form di creazione prenotazione allo stato iniziale.
     *
     */
    private void pulisciForm() {
        handleAzzeraFiltri(null);
        cbDocente.setValue(null);
        cbAttivita.setValue(null);
        txtNomeAttivita.clear();
        chbRicorrenza.setSelected(false);
    }

    /**
     * @brief Popola le ComboBox di ora inizio e ora fine con fasce da 30 minuti (08:00 - 20:00).
     */
    private void popolaOrari() {
        List<LocalTime> orari = new ArrayList<>();
        for (int h = 8; h <= 20; h++) {
            orari.add(LocalTime.of(h, 0));
            if (h < 20) {
                orari.add(LocalTime.of(h, 30));
            }
        }
        cbOraInizio.getItems().setAll(orari);
        cbOraFine.getItems().setAll(orari);
    }
    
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

    lblAlert.setStyle("-fx-text-fill: red;");   //testo in Rosso
    lblAlert.setText(testo);        

    pausaErrore = new PauseTransition(Duration.seconds(2));   
    pausaErrore.setOnFinished(event -> lblAlert.setText(""));     // dura 2 secondi e poi torna vuoto
    pausaErrore.play();
}

    /**
     * @brief Visualizza un messaggio di successo nella label di notifica.
     *
     * Imposta il colore del testo su verde (#2e7d32) e assegna il messaggio a @c lblAlert.
     *
     * @param msg Testo del messaggio di conferma da mostrare all'utente.
     */
    private void mostraSuccesso(String msg) {
        lblAlert.setStyle("-fx-text-fill: #2e7d32;");
        lblAlert.setText(msg);
    }
   
   /**
   * @brief inserisce l'aula che viene selezionata nella schermata VisualizzaAule
   * @see VisualizzaAuleController
   **/
   public void setAulaScelta(Aula a){
        cbAula.setValue(a);
    }
    
}
