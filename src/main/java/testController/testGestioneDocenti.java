package testController;

import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class testGestioneDocenti extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Percorso esatto basato sul tuo screenshot!
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/oop/prenotazioniauleg19/GestioneDocentiView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        stage.setTitle("Test Gestione Docenti");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
