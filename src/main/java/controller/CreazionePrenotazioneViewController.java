/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.util.UUID;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.*;

/**
 * FXML Controller class
 *
 * @author giuse
 */
public class CreazionePrenotazioneViewController implements Initializable {

    @FXML
    private DatePicker dpFiltraData;
    @FXML
    private TextField txtFiltraOraInizio;
    @FXML
    private TextField txtFiltraOraFine;
    @FXML
    private TextField txtFiltraCapienzaMinima;
    @FXML
    private Button btnApplicaFiltri;
    @FXML
    private Button btnAzzeraFiltri;
    @FXML
    private DatePicker dpData;
    @FXML
    private TextField txtOraInizio;
    @FXML
    private TextField txtOraFine;
    @FXML
    private TextField txtCapienzaMinima;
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
    private Button btnConferma;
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
    private final ObservableList<Aula> auleFiltrate = FXCollections.observableArrayList();
    private final ObservableList<Prenotazione> prenotazioniTabella = FXCollections.observableArrayList();
    
/// formatto in modo che accetti sia "9:00" che "09:00"
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("H:mm");

    /**
     * @brief Inizializza la classe controller e i componenti dell'interfaccia grafica.
     *
     * Configura le colonne della TableView, collega la lista osservabile delle aule
     * filtrate a tabella e ComboBox, inserisce i tipi di attività, imposta il binding
     * e il listener per la ricorrenza settimanale e carica da file binario aule,
     * prenotazioni e docenti.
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
        
        tvAule.setItems(prenotazioniTabella);
        cbAula.setItems(auleFiltrate);

        cbAttivita.setItems(FXCollections.observableArrayList(TipoAttivitaEnum.values()));

        /// se non checko "ricorrente", non si può impostare la data di fine ricorrenza
        dpFineRicorrenza.disableProperty().bind(chbRicorrenza.selectedProperty().not());

        /// se rimuovo il tick da checkbox svuota il campo della data
        chbRicorrenza.selectedProperty().addListener((obs, oldVal, isSelected) -> {
            if (!isSelected) {
                dpFineRicorrenza.setValue(null);
            }
        });

        lblAlert.setText("");
        lblAlert.setWrapText(true);

        /// caricamento dai file
        this.elencoAule = storageAule.carica();
        this.prenotazioni = storagePrenotazioni.carica();
        
        prenotazioniTabella.setAll(this.prenotazioni);
        
        cbDocente.setItems(FXCollections.observableArrayList(storageDocenti.carica()));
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

        /// prendo i dati dai textfield dei filtri
        LocalDate data = dpFiltraData.getValue();
        LocalTime inizio = parseOrario(txtFiltraOraInizio.getText());
        LocalTime fine = parseOrario(txtFiltraOraFine.getText());

        int capienzaMin = 0;
        /// trim serve per rimuovere gli spazi dal textfield
        String capienzaText = txtFiltraCapienzaMinima.getText().trim();
        if (!capienzaText.isEmpty()) {
            try {
                capienzaMin = Integer.parseInt(capienzaText);
                if (capienzaMin < 0) {
                    mostraErrore("La capienza minima deve essere positiva.");
                    return;
                }
            } catch (NumberFormatException e) {
                mostraErrore("Inserisci un numero intero valido per la capienza.");
                return;
            }
        }

        /// Applicazione filtri sulla lista completa delle aule
        List<Aula> risultato = new ArrayList<>();

        boolean filtraPerOrario = (data != null || !txtFiltraOraInizio.getText().trim().isEmpty() || !txtFiltraOraFine.getText().trim().isEmpty());

        if (filtraPerOrario) {
            if (data == null || inizio == null || fine == null) {
                mostraErrore("Per filtrare la disponibilità inserisci data, inizio e fine (es. 09:00).");
                return;
            }
            if (!inizio.isBefore(fine)) {
                mostraErrore("L'orario di inizio deve precedere quello di fine.");
                return;
            }
        }

        for (Aula a : elencoAule) {
            if (!a.isAttiva() || a.getCapienza() < capienzaMin) {
                continue;
            }
            if (filtraPerOrario && !isAulaLibera(a, data, inizio, fine)) {
                continue;
            }
            risultato.add(a);
        }

        /// aggiorna le aule filtrate
        auleFiltrate.setAll(risultato);
        pulisciSelezioneAula();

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
        txtFiltraOraInizio.clear();
        txtFiltraOraFine.clear();
        txtFiltraCapienzaMinima.clear();
        lblAlert.setText("");
        pulisciSelezioneAula();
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
        LocalDate dataInizio = dpData.getValue();
        LocalTime inizio = parseOrario(txtOraInizio.getText());
        LocalTime fine = parseOrario(txtOraFine.getText());
        if (dataInizio == null || inizio == null || fine == null || !inizio.isBefore(fine)) {
            mostraErrore("Specifica data e fascia oraria valide.");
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

        int capienzaMin = 0;
        String capienzaText = txtCapienzaMinima.getText().trim();
        if (!capienzaText.isEmpty()) {
            try {
                capienzaMin = Integer.parseInt(capienzaText);
                if (capienzaMin < 0) {
                    mostraErrore("La capienza minima deve essere positiva.");
                    return;
                }
            } catch (NumberFormatException e) {
                mostraErrore("Inserisci un numero intero valido per la capienza.");
                return;
            }
        }
        if (aulaSelezionata.getCapienza() < capienzaMin) {
            mostraErrore("L'aula selezionata ha una capienza inferiore a quella minima richiesta.");
            return;
        }

        /// controllo che tipo di prenotazione è (normale o ricorrente)
        List<LocalDate> dateDaPrenotare = new ArrayList<>();
        LocalDate dataFine = null;
        if (chbRicorrenza.isSelected()) {
            dataFine = dpFineRicorrenza.getValue();
            if (dataFine == null || dataFine.isBefore(dataInizio)) {
                mostraErrore("La data di fine ricorrenza deve essere uguale o successiva alla data iniziale.");
                return;
            }
            LocalDate corrente = dataInizio;
            while (!corrente.isAfter(dataFine)) {
                dateDaPrenotare.add(corrente);
                /// funzione già presente in java, aggiunge una settimana al tipo data
                corrente = corrente.plusWeeks(1);
            }
        } else {
            /// Se non è ricorrente, aggiungo solo 1 data
            dateDaPrenotare.add(dataInizio);
        }

        for (LocalDate d : dateDaPrenotare) {
            if (!isAulaLibera(aulaSelezionata, d, inizio, fine)) {
                mostraErrore("Conflitto: aula già occupata in data " + d + ".");
                return;
            }
            if (!isDocenteLibero(docente, d, inizio, fine)) {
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

        prenotazioniTabella.setAll(prenotazioni);
        
        pulisciForm();
        handleApplicaFiltri(null);
        mostraSuccesso("Prenotazione registrata (" + dateDaPrenotare.size() + " occorrenza/e).");
    }

    /// Inizio metodi di utilita' interni

    /**
     * @brief Carica tutte le aule attive senza filtri.
     */
    private void caricaAuleAttive() {
        List<Aula> attive = new ArrayList<>();
        for (Aula a : elencoAule) {
            if (a.isAttiva()) {
                attive.add(a);
            }
        }
        auleFiltrate.setAll(attive);
    }

    /**
     * @brief Controlla se l'aula ha già una prenotazione libera nella data e fascia oraria indicate.
     * 
     * @param aula Aula di cui verificare la disponibilità.
     * @param data Data della prenotazione da controllare.
     * @param inizio Orario di inizio della fascia richiesta.
     * @param fine Orario di fine della fascia richiesta.
     * @return true se l'aula è libera nella fascia oraria indicata, false in caso di conflitto.
     */
    private boolean isAulaLibera(Aula aula, LocalDate data, LocalTime inizio, LocalTime fine) {
        for (Prenotazione p : prenotazioni) {
            if (p.getAula() == null) {
                continue;
            }

            if (p.getAula().getCodice().equals(aula.getCodice()) && p.getData().equals(data)) {
                boolean siSovrappone = inizio.isBefore(p.getOraFine()) && fine.isAfter(p.getOraInizio());
                if (siSovrappone) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * @brief Converte una stringa in un oggetto LocalTime utilizzando il formatter @c TIME_FMT.
     * 
     * @param testo Stringa contenente l'orario da convertire.
     * @return LocalTime corrispondente, oppure null se il testo è vuoto o non valido.
     */
    private LocalTime parseOrario(String testo) {
        if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(testo.trim(), TIME_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /// metodi per pulire le varie sezioni (dopo averle usate)

    /**
     * @brief Deseleziona l'aula correntemente scelta sia nella tabella sia nella ComboBox.
     */
    private void pulisciSelezioneAula() {
        /// la rimuove dal filtro a lato
        cbAula.setValue(null);
    }

    /**
     * @brief Ripristina tutti i campi del form di creazione prenotazione allo stato iniziale.
     *
     */
    private void pulisciForm() {
        dpData.setValue(null);
        txtOraInizio.clear();
        txtOraFine.clear();
        txtCapienzaMinima.clear();
        pulisciSelezioneAula();
        cbDocente.setValue(null);
        cbAttivita.setValue(null);
        txtNomeAttivita.clear();
        chbRicorrenza.setSelected(false);
    }

    /**
     * @brief Visualizza un messaggio di errore nella label di notifica.
     *
     * Imposta il colore del testo su rosso (#c62828) e assegna il messaggio a @c lblAlert.
     *
     * @param msg Testo del messaggio di errore da mostrare all'utente.
     */
    private void mostraErrore(String msg) {
        lblAlert.setStyle("-fx-text-fill: #c62828;");
        lblAlert.setText(msg);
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
    * @brief Controlla se il docente è libero nella data e fascia oraria indicate.
    *
    * @param docente Docente di cui verificare la disponibilità.
    * @param data Data della prenotazione da controllare.
    * @param inizio Orario di inizio della fascia richiesta.
    * @param fine Orario di fine della fascia richiesta.
    * @return true se il docente è libero nella fascia oraria indicata, false in caso di conflitto.
    */
   private boolean isDocenteLibero(Docente docente, LocalDate data, LocalTime inizio, LocalTime fine) {
       for (Prenotazione p : prenotazioni) {
           if (p.getDocente() == null || p.getDocente().getEmail() == null) {
               continue;
           }

           boolean stessoDocente = p.getDocente().getEmail().equalsIgnoreCase(docente.getEmail());
           if (stessoDocente && p.getData().equals(data)) {
               boolean siSovrappone = inizio.isBefore(p.getOraFine()) && fine.isAfter(p.getOraInizio());
               if (siSovrappone) {
                   return false;
               }
           }
       }
       return true;
       }
   
   
   // @brief inserisce l'aula che viene selezionata nella schermata VisualizzaAule
   // @see VisualizzaAuleController
    private void setAulaScelta(Aula a){
        cbAula.setValue(a);
    }
    
}
