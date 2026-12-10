package cl.duoc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception{
        stage.setScene(new Scene(FXMLLoader.load(App.class.getResource("view/main-voew-fxml"))));
        stage.setTitle("RutaGo");
        stage.show();
    }

    public static void irA(Stage stage,String vista) throws IOException{
        stage.getScene().setRoot(FXMLLoader.load(App.class.getResource("view/"+vista)));
        stage.sizeToScene();
    }
}
