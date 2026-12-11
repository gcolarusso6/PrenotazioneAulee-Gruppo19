/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.io.IOException;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.ArchivioStorage;
import model.FileBinarioStorage;
import model.Prenotazione;

/**
 *
 * @author aless
 */
public class HomeController {
    private ArchivioStorage<Prenotazione> storage = new FileBinarioStorage<>("prenotazioni.dat");
    private ObservableList<Prenotazione> prenotazioni = FXCollections.observableArrayList();
    @FXML
    private StackPane contentArea;
    
    @FXML
    public void initialize(){
        mostraHome();
        prenotazioni.addAll(storage.carica());
            // elimino le vecchie prenotazioni che non servono oramai più
        boolean rimosse = prenotazioni.removeIf(p -> p.getData().isBefore(LocalDate.now()));
        if (rimosse) {
        storage.salva(prenotazioni);
        }
    }
    
        /**
     * @brief Carica una vista FXML nell'area centrale dell'interfaccia.
     *
     * Recupera la risorsa FXML indicata, ne carica la struttura grafica
     * e sostituisce il contenuto attualmente presente nell'area centrale.
     *
     * @param percorso Percorso della risorsa FXML da caricare.
     *
     * @pre Il percorso deve identificare una risorsa FXML esistente.
     * @post La nuova schermata viene visualizzata nell'area centrale.
     * @throws IOException Se si verifica un errore durante il caricamento
     * della risorsa FXML.
     */
    
    private void caricaSchermata(String percorso){
        
        try{
            //javaFX cerca il file che vogliamo visualizzare
            FXMLLoader loader = new FXMLLoader(getClass().getResource(percorso));
            
            //il file FXML viene trasformato in una struttura grafica jafaFX
            Parent schermata = loader.load();
            
            //sostituisce il contenuto dello StackPane e inserisce la nuova schermata
            contentArea.getChildren().setAll(schermata);
            
            
        }catch(IOException e){
            e.printStackTrace();
        }
    }
    
    
    /**
     * @brief Visualizza la schermata iniziale dell'applicazione.
     *
     * Svuota l'area centrale, rimuovendo l'eventuale schermata precedentemente
     * caricata.
     *
     * @post L'area centrale risulta priva di contenuti.
     */
    
    @FXML
    private void mostraHome() {
        if (contentArea.getScene() != null) {
            try {
                Parent root = FXMLLoader.load(getClass().getResource("/view/HomeView.fxml"));
                contentArea.getScene().setRoot(root);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    @FXML
    private void mostraCreazionePrenotazione(){
        caricaSchermata("/view/CreazionePrenotazioneView.fxml");
    }
    
    @FXML
    private void mostraVisualizzazioneAule(){
        caricaSchermata("/view/VisualizzaAule.fxml");
        
    }
    
    @FXML
    private void mostraCalendarioDocenti(){
        caricaSchermata("/view/CalendarioDocentiView.fxml");
    }
    
    @FXML
    private void mostraMiePrenotazioni(){
        caricaSchermata("/view/LeMiePrenotazioniView.fxml");
    }
    
     @FXML
    private void mostraGestioneAule(){
        caricaSchermata("/view/GestioneAuleView.fxml");
        
    }
    
    @FXML
    private void mostraGestioneDocenti(){
        caricaSchermata("/view/GestioneDocentiView.fxml");
        
    }
    
    @FXML
    private void mostraPrenotazioniDaRiallocare(){
        caricaSchermata("/view/PrenotazioniDaRiallocareView.fxml");
        
    }
    
    @FXML
    private void apriModuloEsterno(){
        caricaSchermata("/view/RichiesteDocentiView.fxml");
        
    }
    
    /**
     * @brief Chiude la finestra principale 
     *
     * Recupera lo Stage associato all'area centrale e ne richiede
     * la chiusura.
     */
    
    @FXML
    private void logout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/AutenticazioneOperatoreView.fxml"));
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    
    @FXML
    private void esci(){
        //metodo per chiudere l'applicazione
        Stage stage = (Stage) contentArea.getScene().getWindow();
        stage.close();
    }
}
