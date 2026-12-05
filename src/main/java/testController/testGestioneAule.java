/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package testController;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
/**
 *
 * @author nicol
 */
public class testGestioneAule extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // Punta direttamente al tuo FXML singolo per testarlo
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it.diem.oop.prenotazioniauleg19/GestioneAuleView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        stage.setTitle("Test Gestione Aule");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }   
}