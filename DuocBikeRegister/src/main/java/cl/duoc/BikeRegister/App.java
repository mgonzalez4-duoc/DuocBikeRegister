package cl.duoc.BikeRegister;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/BikeRegister/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1120, 760);
        scene.getStylesheets().add(App.class.getResource("/cl/duoc/BikeRegister/css/estilos.css").toExternalForm());
        stage.setTitle("DuocBikeRegister | Registro de vehículos");
        stage.setMinWidth(1200);
        stage.setMinHeight(800);
        stage.setScene(scene);
        stage.show();
    }
}
