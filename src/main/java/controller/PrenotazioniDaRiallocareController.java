/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.*;
/**
 *
 * @author noemi
 */
public class PrenotazioniDaRiallocareController implements Initializable {

    @FXML
    private Label lblAlert;
    @FXML
    private ComboBox<Aula> cbFiltroAulaOriginaria;
    @FXML
    private ComboBox<Docente> cbFiltroDocente;
    @FXML
    private Button btnAzzeraFiltri;

    @FXML
    private DatePicker dpData;
    @FXML
    private TextField txtOraInizio;
    @FXML
    private TextField txtOraFine;
    @FXML
    private TextField txtCodicePrenotazione;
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
    private Button btnRialloca;
    @FXML
    private Button btnCancella;
    @FXML
    private Button btnEliminaOccorrenzeFuture;

    @FXML
    private TableView<Prenotazione> tvPrenotazioni;
    @FXML
    private TableColumn<Prenotazione, String> colCodice;
    @FXML
    private TableColumn<Prenotazione, LocalDate> colData;
    @FXML
    private TableColumn<Prenotazione, LocalTime> colOraInizio;
    @FXML
    private TableColumn<Prenotazione, LocalTime> colOraFine;
    @FXML
    private TableColumn<Prenotazione, Aula> colAulaOriginaria;
    @FXML
    private TableColumn<Prenotazione, Docente> colDocente;
    @FXML
    private TableColumn<Prenotazione, Integer> colCapienzaMinima;
    
    private final ArchivioStorage<Aula> storageAule = new FileBinarioStorage<>("aule.dat");
    private final ArchivioStorage<Docente> storageDocenti = new FileBinarioStorage<>("docenti.dat");
    private final ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");
    private final ArchivioStorage<Prenotazione> storagePrenotazioniDaRiallocare = new FileBinarioStorage<>("DaRiallocare.dat");
    private List<Aula> elencoAule = new ArrayList<>();
    private List<Docente> elencoDocenti = new ArrayList<>();
    private List<Prenotazione> prenotazioni = new ArrayList<>();
    private final ObservableList<Prenotazione> prenotazioniDaRiallocare = FXCollections.observableArrayList();

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("H:mm");
    
    /**
     * @brief Inizializza la classe controller, la tabella, i filtri e gli archivi.
     *
     * Configura le colonne della TableView, collega la lista osservabile,
     * inizializza i ComboBox, carica i dati dai file binari, registra i listener
     * per filtri e selezione riga e aggiorna la tabella iniziale.
     *
     * @param url Percorso FXML di inizializzazione.
     * @param rb Risorse di localizzazione.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        prenotazioniDaRiallocare.addAll(storagePrenotazioniDaRiallocare.carica());
            // elimino le vecchie prenotazioni che non servono oramai più
        boolean rimosse = prenotazioniDaRiallocare.removeIf(p -> p.getData().isBefore(LocalDate.now()));
        if (rimosse) {
        storagePrenotazioniDaRiallocare.salva(prenotazioniDaRiallocare);
        }
        ObservableList<Aula> listaAule = FXCollections.observableArrayList(storageAule.carica());
        colCodice.setCellValueFactory(new PropertyValueFactory<>("id"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));
        colOraInizio.setCellValueFactory(new PropertyValueFactory<>("oraInizio"));
        colOraFine.setCellValueFactory(new PropertyValueFactory<>("oraFine"));
        colAulaOriginaria.setCellValueFactory(new PropertyValueFactory<>("aula"));
        colDocente.setCellValueFactory(new PropertyValueFactory<>("docente"));
        colCapienzaMinima.setCellValueFactory(new PropertyValueFactory<>("capienzaMinima"));

        tvPrenotazioni.setItems(prenotazioniDaRiallocare);
        cbAttivita.setItems(FXCollections.observableArrayList(TipoAttivitaEnum.values()));

        lblAlert.setText("");
        lblAlert.setWrapText(true);
        txtCodicePrenotazione.setEditable(false);

        caricaArchivi();
        
        // Aggiorna la tabella quando cambiano i filtri
        cbFiltroAulaOriginaria.valueProperty().addListener((obs, oldVal, newVal) -> aggiornaTabella());
        cbFiltroDocente.valueProperty().addListener((obs, oldVal, newVal) -> aggiornaTabella());
        
        // Carica nel form i dettagli della riga selezionata
        tvPrenotazioni.getSelectionModel().selectedItemProperty().addListener(
                (obs, vecchia, selezionata) -> popolaDettagli(selezionata)
        );
        
        // Mostra subito le prenotazioni da riallocare (o un avviso se l'elenco è vuoto)
        aggiornaTabella();
        if (prenotazioniDaRiallocare.isEmpty()) {
            lblAlert.setText("Nessuna prenotazione da riallocare presente.");
        }
    }
    
    /**
     * @brief Ripulisce i filtri e il form, poi ricarica la tabella.
     *
     * @param event Evento generato dalla pressione del pulsante azzera filtri.
     */
    @FXML
    private void handleAzzeraFiltri(ActionEvent event) {
        cbFiltroAulaOriginaria.setValue(null);
        cbFiltroDocente.setValue(null);
        lblAlert.setText("");
        pulisciForm();
        aggiornaTabella();
    }
    
    /**
     * @brief Valida i dati e i vincoli di disponibilità/capienza, rialloca la prenotazione e salva su file.
     *
     * Aggiorna i campi della prenotazione selezionata, imposta @c daRiallocare a @c false
     * e salva l'elenco aggiornato su @c prenotazioni.dat.
     *
     * @param event Evento generato dalla pressione del pulsante rialloca.
     */
    @FXML
    private void handleRiallocaPrenotazione(ActionEvent event) {
        lblAlert.setText("");
        Prenotazione selezionata = tvPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Seleziona una prenotazione dalla tabella.");
            return;
        }

        Aula nuovaAula = cbAula.getValue();
        if (nuovaAula == null) {
            mostraErrore("Seleziona un'aula dal menu a tendina.");
            return;
        }
        if (!nuovaAula.isAttiva()) {
            mostraErrore("L'aula selezionata non è attiva.");
            return;
        }

        LocalDate nuovaData = dpData.getValue();
        LocalTime inizio = parseOrario(txtOraInizio.getText());
        LocalTime fine = parseOrario(txtOraFine.getText());
        if (nuovaData == null || inizio == null || fine == null || !inizio.isBefore(fine)) {
            mostraErrore("Specifica data e fascia oraria valide (ora di fine successiva all'inizio).");
            return;
        }

        Docente docente = cbDocente.getValue();
        TipoAttivitaEnum tipo = cbAttivita.getValue();
        String denominazione = txtNomeAttivita.getText().trim();
        if (docente == null || tipo == null || denominazione.isEmpty()) {
            mostraErrore("Compila docente, tipo di attività e denominazione.");
            return;
        }

        // Controlla la capienza minima (se inserita) e la capienza dell'aula scelta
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
        
        // Verifica tramite il Model che l'aula scelta abbia capienza sufficiente
        if(!nuovaAula.soddisfaCapienza(capienzaMin)){
            mostraErrore("L'aula selezionata ha una capienza inferiore a quella minima richiesta.");
            return;
        }

        // Verifica che né l'aula né il docente abbiano sovrapposizioni nella fascia scelta
        if (!isAulaLibera(selezionata, nuovaAula, nuovaData, inizio, fine)) {
            mostraErrore("Conflitto: aula già occupata in data " + nuovaData + " nella fascia scelta.");
            return;
        }

        if (!isDocenteLibero(selezionata, docente, nuovaData, inizio, fine)) {
            mostraErrore("Conflitto: il docente ha già un impegno in data " + nuovaData + " nella fascia scelta.");
            return;
        }

        // Aggiorna i campi e segna la prenotazione come non più da riallocare
        selezionata.setAula(nuovaAula);
        selezionata.setDocente(docente);
        selezionata.setTipoAttivita(tipo);
        selezionata.setDenominazione(denominazione);
        selezionata.setCapienzaMinima(capienzaMin);
        selezionata.setData(nuovaData);
        selezionata.setOraInizio(inizio);
        selezionata.setOraFine(fine);
        selezionata.setDaRiallocare(false);

        if (storagePrenotazioni.salva(prenotazioni) == null) {
            mostraErrore("Errore durante il salvataggio delle prenotazioni su file.");
            return;
        }

        pulisciForm();
        aggiornaTabella();
        mostraSuccesso("Prenotazione riallocata con successo.");
    }
    
    /**
     * @brief Cancella la singola prenotazione selezionata dopo conferma e salva su file.
     *
     * @param event Evento generato dalla pressione del pulsante cancella.
     */
    @FXML
    private void handleCancellaPrenotazione(ActionEvent event) {
        lblAlert.setText("");
        Prenotazione selezionata = tvPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Seleziona una prenotazione da cancellare.");
            return;
        }

        if (!conferma("Vuoi cancellare la prenotazione selezionata?")) {
            return;
        }

        prenotazioni.remove(selezionata);
        if (storagePrenotazioni.salva(prenotazioni) == null) {
            mostraErrore("Errore durante il salvataggio su file.");
            return;
        }

        pulisciForm();
        aggiornaTabella();
        mostraSuccesso("Prenotazione cancellata.");
    }
    
    /**
     * @brief Elimina la prenotazione selezionata e le occorrenze future della stessa serie.
     *
     * Rimuove la prenotazione di riferimento e le occorrenze con data uguale o successiva
     * appartenenti alla stessa serie ricorrente, poi salva su file.
     *
     * @param event Evento generato dalla pressione del pulsante elimina occorrenze future.
     */
    @FXML
    private void handleEliminaOccorrenzeFuture(ActionEvent event) {
        lblAlert.setText("");
        Prenotazione selezionata = tvPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Seleziona una prenotazione di riferimento.");
            return;
        }

        if (!conferma("Vuoi eliminare questa prenotazione e le occorrenze future collegate?")) {
            return;
        }

        LocalDate dataRif = selezionata.getData();
        String idSerie = (selezionata instanceof PrenotazioneRicorrente)
                ? ((PrenotazioneRicorrente) selezionata).getIdSerie()
                : null;

        prenotazioni.removeIf(p -> {
            if (p.getData() == null || dataRif == null || p.getData().isBefore(dataRif)) {
                return false;
            }
            if (idSerie != null && p instanceof PrenotazioneRicorrente) {
                return Objects.equals(idSerie, ((PrenotazioneRicorrente) p).getIdSerie());
            }
            return p.equals(selezionata);
        });

        if (storagePrenotazioni.salva(prenotazioni) == null) {
            mostraErrore("Errore durante il salvataggio su file.");
            return;
        }

        pulisciForm();
        aggiornaTabella();
        mostraSuccesso("Occorrenze future eliminate.");
    }

    // Carica aule, docenti e prenotazioni da file, scartando eventuali elementi null
    private void caricaArchivi() {
        List<Aula> caricateAule = storageAule.carica();
        elencoAule = (caricateAule != null) ? new ArrayList<>(caricateAule) : new ArrayList<>();
        elencoAule.removeIf(Objects::isNull);

        List<Docente> caricatiDocenti = storageDocenti.carica();
        elencoDocenti = (caricatiDocenti != null) ? new ArrayList<>(caricatiDocenti) : new ArrayList<>();
        elencoDocenti.removeIf(Objects::isNull);

        List<Prenotazione> caricatePrenotazioni = storagePrenotazioni.carica();
        prenotazioni = (caricatePrenotazioni != null) ? new ArrayList<>(caricatePrenotazioni) : new ArrayList<>();
        prenotazioni.removeIf(Objects::isNull);

        cbFiltroAulaOriginaria.setItems(FXCollections.observableArrayList(elencoAule));
        cbAula.setItems(FXCollections.observableArrayList(elencoAule));
        cbFiltroDocente.setItems(FXCollections.observableArrayList(elencoDocenti));
        cbDocente.setItems(FXCollections.observableArrayList(elencoDocenti));
    }
    
    // Filtra per flag daRiallocare, aula e docente, poi ordina cronologicamente
    private void aggiornaTabella() {
        Aula aulaFiltro = cbFiltroAulaOriginaria.getValue();
        Docente docenteFiltro = cbFiltroDocente.getValue();

        List<Prenotazione> filtrate = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (!p.isDaRiallocare()) {
                continue;
            }
            if (aulaFiltro != null && !Objects.equals(p.getAula(), aulaFiltro)) {
                continue;
            }
            if (docenteFiltro != null && !Objects.equals(p.getDocente(), docenteFiltro)) {
                continue;
            }
            filtrate.add(p);
        }

        filtrate.sort(Comparator
                .comparing(Prenotazione::getData, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Prenotazione::getOraInizio, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Prenotazione::getOraFine, Comparator.nullsLast(Comparator.naturalOrder())));

        prenotazioniDaRiallocare.setAll(filtrate);
    }
    
    // Riempie i campi del form con i dati della prenotazione selezionata
    private void popolaDettagli(Prenotazione p) {
        if (p == null) {
            pulisciForm();
            return;
        }
        dpData.setValue(p.getData());
        txtOraInizio.setText(p.getOraInizio() != null ? p.getOraInizio().format(TIME_FMT) : "");
        txtOraFine.setText(p.getOraFine() != null ? p.getOraFine().format(TIME_FMT) : "");
        txtCodicePrenotazione.setText(p.getId());
        txtCapienzaMinima.setText(String.valueOf(p.getCapienzaMinima()));
        cbAula.setValue(p.getAula());
        cbDocente.setValue(p.getDocente());
        cbAttivita.setValue(p.getTipoAttivita());
        txtNomeAttivita.setText(p.getDenominazione());
    }
    
    // Controlla che l'aula non abbia prenotazioni attive sovrapposte nella fascia richiesta
    private boolean isAulaLibera(Prenotazione ignorata, Aula aula,
            LocalDate data, LocalTime inizio, LocalTime fine) {

        for (Prenotazione p : prenotazioni) {

            // Ignora la prenotazione da riallocare e quelle non valide
            if (p.equals(ignorata) || p.isDaRiallocare()
                    || p.getAula() == null || p.getData() == null) {
                continue;
            }

            // Verifica che aula e data coincidano
            if (p.getAula().getCodice().equals(aula.getCodice())
                    && p.getData().equals(data)) {

                // Controlla la sovrapposizione tramite il Model
                if (p.haStessaFasciaOraria(data, inizio, fine)) {
                    return false;
                }
            }
        }

        return true;
    }

    // Controlla che il docente non abbia altre prenotazioni attive sovrapposte nella fascia richiesta
    private boolean isDocenteLibero(Prenotazione ignorata, Docente docente,
            LocalDate data, LocalTime inizio, LocalTime fine) {

        for (Prenotazione p : prenotazioni) {

            // Ignora la prenotazione da riallocare e quelle non valide
            if (p.equals(ignorata) || p.isDaRiallocare()
                    || p.getDocente() == null || p.getData() == null) {
                continue;
            }

            // Verifica che docente e data coincidano
            if (p.getDocente().equals(docente) && p.getData().equals(data)) {

                // Controlla la sovrapposizione tramite il Model
                if (p.haStessaFasciaOraria(data, inizio, fine)) {
                    return false;
                }
            }
        }

        return true;
    }

    // Converte una stringa oraria in LocalTime usando TIME_FMT (restituisce null se non valida)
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
    // Deseleziona la tabella e svuota tutti i campi del form

    private void pulisciForm() {
        tvPrenotazioni.getSelectionModel().clearSelection();
        dpData.setValue(null);
        txtOraInizio.clear();
        txtOraFine.clear();
        txtCodicePrenotazione.clear();
        txtCapienzaMinima.clear();
        cbAula.setValue(null);
        cbDocente.setValue(null);
        cbAttivita.setValue(null);
        txtNomeAttivita.clear();
    }

    // Mostra un messaggio di errore in rosso
    private void mostraErrore(String msg) {
        lblAlert.setStyle("-fx-text-fill: #c62828;");
        lblAlert.setText(msg);
    }
    
    // Mostra un messaggio di successo in verde
    private void mostraSuccesso(String msg) {
        lblAlert.setStyle("-fx-text-fill: #2e7d32;");
        lblAlert.setText(msg);
    }
    
    // Apre una finestra di conferma e restituisce true se l'utente preme OK
    private boolean conferma(String testo) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText(null);
        alert.setContentText(testo);
        Optional<ButtonType> res = alert.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }
}
