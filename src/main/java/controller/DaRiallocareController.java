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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.PauseTransition;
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
import javafx.util.Duration;
import model.ArchivioStorage;
import model.Aula;
import model.Docente;
import model.FileBinarioStorage;
import model.Prenotazione;
import model.PrenotazioneRicorrente;
import model.TipoAttivitaEnum;

/**
 * FXML Controller class
 *
 * @author noemi
 */
public class DaRiallocareController implements Initializable {

    @FXML
    private Label lblAlert;
    @FXML
    private ComboBox<Aula> cbFiltroAulaOriginaria;
    @FXML
    private ComboBox<Docente> cbFiltroDocente;

    @FXML
    private DatePicker dpData;
    @FXML
    private ComboBox<LocalTime> ComboInzio;
    @FXML
    private ComboBox<LocalTime> ComboFine;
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

    /// carico dalla memoria
    private final ArchivioStorage<Aula> storageAule = new FileBinarioStorage<>("aule.dat");
    private final ArchivioStorage<Docente> storageDocenti = new FileBinarioStorage<>("docenti.dat");
    private final ArchivioStorage<Prenotazione> storagePrenotazioni = new FileBinarioStorage<>("prenotazioni.dat");
    //aggiunto
    private final ArchivioStorage<Prenotazione> storageDaRiallocare = new FileBinarioStorage<>("daRiallocare.dat");

    private List<Aula> elencoAule = new ArrayList<>();
    private List<Docente> elencoDocenti = new ArrayList<>();
    private List<Prenotazione> prenotazioniEffettive = new ArrayList<>();
    private List<Prenotazione> prenotazioniDaRiallocare = new ArrayList<>();

    private PauseTransition pausaErrore;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("H:mm");

    /**
     * @brief Configura le colonne della TableView, carica da file binario aule, docenti
     * e prenotazioni (separando effettive e da riallocare) e registra i listener.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        /// popolamento della tabella
        colCodice.setCellValueFactory(new PropertyValueFactory<>("id"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));
        colOraInizio.setCellValueFactory(new PropertyValueFactory<>("oraInizio"));
        colOraFine.setCellValueFactory(new PropertyValueFactory<>("oraFine"));
        colAulaOriginaria.setCellValueFactory(new PropertyValueFactory<>("aula"));
        colDocente.setCellValueFactory(new PropertyValueFactory<>("docente"));
        colCapienzaMinima.setCellValueFactory(new PropertyValueFactory<>("capienzaMinima"));

        cbAttivita.getItems().setAll(TipoAttivitaEnum.values());

        List<LocalTime> orari = new ArrayList<>();
        for (int h = 8; h <= 20; h++) {
            orari.add(LocalTime.of(h, 0));
            orari.add(LocalTime.of(h, 30));
        }
        ComboInzio.getItems().setAll(orari);
        ComboFine.getItems().setAll(orari);

        /// caricamento dai file
        caricaArchivi();

        /// listener per filtri e selezione riga
        cbFiltroAulaOriginaria.valueProperty().addListener((obs, oldVal, newVal) -> aggiornaTabella());
        cbFiltroDocente.valueProperty().addListener((obs, oldVal, newVal) -> aggiornaTabella());
        tvPrenotazioni.getSelectionModel().selectedItemProperty().addListener(
                (obs, vecchia, selezionata) -> popolaDettagli(selezionata)
        );

        aggiornaTabella();
        if (tvPrenotazioni.getItems().isEmpty()) {
            lblAlert.setText("Nessuna prenotazione da riallocare presente.");
        }
        //tvPrenotazioni.setItems(prenotazioniDaRiallocare);
    }
        // [MODIFICATO] Carica separatamente prenotazioni.dat e daRiallocare.dat invece di dividerli da un solo file
        private void caricaArchivi() {

        elencoAule = storageAule.carica();

        elencoDocenti = storageDocenti.carica();

        prenotazioniEffettive =
                new ArrayList<>(storagePrenotazioni.carica());

        prenotazioniDaRiallocare =
                new ArrayList<>(storageDaRiallocare.carica());

        cbFiltroAulaOriginaria.getItems().setAll(elencoAule);

        cbAula.getItems().setAll(
                Aula.filtraAttive(elencoAule));

        cbFiltroDocente.getItems().setAll(elencoDocenti);

        cbDocente.getItems().setAll(elencoDocenti);
    }

    // [MODIFICATO] Salva separatamente prenotazioniEffettive e prenotazioniDaRiallocare nei rispettivi file
    private boolean salvaPrenotazioni() {

        boolean salvateEffettive =
                storagePrenotazioni.salva(
                        prenotazioniEffettive) != null;

        boolean salvateDaRiallocare =
                storageDaRiallocare.salva(
                        prenotazioniDaRiallocare) != null;

        return salvateEffettive && salvateDaRiallocare;
    }

    /**
     * @brief Azzera i filtri e il form, poi ripristina la tabella delle prenotazioni da riallocare.
     *
     * @param event Evento generato dalla pressione del pulsante di azzeramento filtri.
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
     * @brief Valida i dati del form, sposta la prenotazione tra quelle effettive e salva su file.
     *
     * @param event Evento generato dalla pressione del pulsante rialloca.
     */
    @FXML
    private void handleRiallocaPrenotazione(ActionEvent event) {
        Prenotazione selezionata = tvPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Seleziona una prenotazione dalla tabella.");
            return;
        }

        /// controllo aula valida
        Aula nuovaAula = cbAula.getValue();
        if (nuovaAula == null) {
            mostraErrore("Seleziona un'aula dal menu a tendina.");
            return;
        }
        if (!nuovaAula.isAttiva()) {
            mostraErrore("L'aula selezionata non è attiva.");
            return;
        }

        /// controllo data, ora inizio e fine
        LocalDate nuovaData = dpData.getValue();
        LocalTime inizio = ComboInzio.getValue();
        LocalTime fine = ComboFine.getValue();

        if (nuovaData == null || inizio == null || fine == null || !inizio.isBefore(fine)) {
            mostraErrore("Specifica data e fascia oraria valide.");
            return;
        }
        // [MODIFICATO] Blocco della riallocazione in una data passata
        if (nuovaData.isBefore(LocalDate.now())) {
            mostraErrore( "Non puoi riallocare una prenotazione " + "in una data passata.");
            return;
        }

        /// controllo docente, tipo attività e denominazione
        Docente docente = cbDocente.getValue();
        TipoAttivitaEnum tipo = cbAttivita.getValue();
        String denominazione = txtNomeAttivita.getText().trim();
        if (docente == null || tipo == null || denominazione.isEmpty()) {
            mostraErrore("Compila docente, tipo di attività e denominazione.");
            return;
        }

        /// controllo capienza minima
        int capienzaMin = 0;
        String capienzaText = txtCapienzaMinima.getText().trim();
        if (!capienzaText.isEmpty()) {
            try {
                capienzaMin = Aula.verificaCapienzaMinima(capienzaText);
                if (capienzaMin == -1) {
                    mostraErrore("La capienza minima deve essere positiva.");
                    return;
                }
            } catch (NumberFormatException e) {
                mostraErrore("Inserisci un numero intero valido per la capienza.");
                return;
            }
        }
        if (!nuovaAula.soddisfaCapienza(capienzaMin)) {
            mostraErrore("L'aula selezionata ha una capienza inferiore a quella minima richiesta.");
            return;
        }

        /// controllo conflitti rispetto alle sole prenotazioni effettive
        if (!Prenotazione.isAulaLibera(prenotazioniEffettive, nuovaAula, nuovaData, inizio, fine)) {
            mostraErrore("Conflitto: aula già occupata in data " + nuovaData + ".");
            return;
        }
        if (!Prenotazione.isDocenteLibero(prenotazioniEffettive, docente, nuovaData, inizio, fine)) {
            mostraErrore("Conflitto: il docente è già impegnato in un'altra aula in data " + nuovaData + ".");
            return;
        }

        /// aggiorna i campi e sposta da "da riallocare" a "effettive"
        selezionata.setAula(nuovaAula);
        selezionata.setDocente(docente);
        selezionata.setTipoAttivita(tipo);
        selezionata.setDenominazione(denominazione);
        selezionata.setCapienzaMinima(capienzaMin);
        selezionata.setData(nuovaData);
        selezionata.setOraInizio(inizio);
        selezionata.setOraFine(fine);
        selezionata.setDaRiallocare(false);

        prenotazioniDaRiallocare.remove(selezionata);
        prenotazioniEffettive.add(selezionata);

        /// salvataggio su file
        if (!salvaPrenotazioni()) {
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
        Prenotazione selezionata = tvPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Seleziona una prenotazione da cancellare.");
            return;
        }

        if (!conferma("Vuoi cancellare la prenotazione selezionata?")) {
            return;
        }

        prenotazioniDaRiallocare.remove(selezionata);
        if (!salvaPrenotazioni()) {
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
     * @param event Evento generato dalla pressione del pulsante elimina occorrenze future.
     */
    @FXML
    private void handleEliminaOccorrenzeFuture(ActionEvent event) {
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

        prenotazioniDaRiallocare.removeIf(p -> daEliminare(p, selezionata, dataRif, idSerie));
        prenotazioniEffettive.removeIf(p -> daEliminare(p, selezionata, dataRif, idSerie));

        if (!salvaPrenotazioni()) {
            mostraErrore("Errore durante il salvataggio su file.");
            return;
        }

        pulisciForm();
        aggiornaTabella();
        mostraSuccesso("Occorrenze future eliminate.");
    }
    private boolean daEliminare(Prenotazione p, Prenotazione selezionata, LocalDate dataRif, String idSerie) {
         // [MODIFICATO] Aggiunto controllo p == null per evitare NullPointerException su p.getData()
        if (p == null || p.getData() == null || dataRif == null || p.getData().isBefore(dataRif)) {
            return false;
        }

        if (idSerie != null) {

            return PrenotazioneRicorrente.controllaIdSerie(idSerie, p);
        }

        return p.equals(selezionata);
    }

    /**
     * @brief Filtra e ordina cronologicamente le prenotazioni da riallocare nella TableView.
     */
    private void aggiornaTabella() {
        Aula aulaFiltro = cbFiltroAulaOriginaria.getValue();
        Docente docenteFiltro = cbFiltroDocente.getValue();

        List<Prenotazione> filtrate = new ArrayList<>();
        for (Prenotazione p : prenotazioniDaRiallocare) {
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

        tvPrenotazioni.getItems().setAll(filtrate);
    }

    /**
     * @brief Popola i campi del form con i dettagli della prenotazione selezionata.
     */
    private void popolaDettagli(Prenotazione p) {
        if (p == null) {
            pulisciForm();
            return;
        }
        dpData.setValue(p.getData());
        ComboInzio.setValue(p.getOraInizio());
        ComboFine.setValue(p.getOraFine());
        txtCodicePrenotazione.setText(p.getId());
        txtCapienzaMinima.setText(String.valueOf(p.getCapienzaMinima()));
        cbAula.setValue(p.getAula() != null && p.getAula().isAttiva() ? p.getAula() : null);
        cbDocente.setValue(p.getDocente());
        cbAttivita.setValue(p.getTipoAttivita());
        txtNomeAttivita.setText(p.getDenominazione());
    }

    /**
     * @brief Ripristina tutti i campi del form allo stato iniziale.
     */
    private void pulisciForm() {
        tvPrenotazioni.getSelectionModel().clearSelection();
        dpData.setValue(null);
        ComboInzio.setValue(null);
        ComboFine.setValue(null);
        txtCodicePrenotazione.clear();
        txtCapienzaMinima.clear();
        cbAula.setValue(null);
        cbDocente.setValue(null);
        cbAttivita.setValue(null);
        txtNomeAttivita.clear();
    }

    /**
     * @brief Visualizza temporaneamente un messaggio di errore in rosso nell'apposita etichetta.
     * @param testo Il messaggio di errore da mostrare all'utente.
     */
    private void mostraErrore(String testo) {
        if (pausaErrore != null) {
            pausaErrore.stop();
        }
        lblAlert.setStyle("-fx-text-fill: red;");
        lblAlert.setText(testo);

        pausaErrore = new PauseTransition(Duration.seconds(2));
        pausaErrore.setOnFinished(event -> lblAlert.setText(""));
        pausaErrore.play();
    }

    /**
     * @brief Visualizza un messaggio di successo in verde nella label di notifica.
     * @param msg Testo del messaggio di conferma da mostrare all'utente.
     */
    private void mostraSuccesso(String msg) {
        if (pausaErrore != null) {
            pausaErrore.stop();
        }
        lblAlert.setStyle("-fx-text-fill: #2e7d32;");
        lblAlert.setText(msg);
    }

    /**
     * @brief Mostra una finestra di conferma e restituisce true se l'utente preme OK.
     */
    private boolean conferma(String testo) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText(null);
        alert.setContentText(testo);
        Optional<ButtonType> res = alert.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }
}
