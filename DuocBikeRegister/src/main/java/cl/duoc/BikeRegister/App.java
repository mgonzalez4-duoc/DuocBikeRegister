package cl.duoc.BikeRegister;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // La ventana principal tiene el menu lateral; las vistas se cargan en su centro
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl/duoc/BikeRegister/view/principal-view.fxml"));

        Scene scene = new Scene(loader.load(), 1280, 800);

        // El CSS se agrega una sola vez aqui y lo heredan todas las vistas
        scene.getStylesheets().add(
                App.class.getResource("/cl/duoc/BikeRegister/css/estilos.css").toExternalForm());

        stage.setTitle("DuocBikeRegister | Control de portería");
        stage.setMinWidth(1150);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.setMaximized(true);   // aprovecha toda la pantalla, como en las maquetas
        stage.show();
    }
}
