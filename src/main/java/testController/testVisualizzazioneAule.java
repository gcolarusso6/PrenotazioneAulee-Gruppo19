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

public class testVisualizzazioneAule extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Percorso esatto basato sul tuo screenshot!
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/VisualizzaAule.fxml"));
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
