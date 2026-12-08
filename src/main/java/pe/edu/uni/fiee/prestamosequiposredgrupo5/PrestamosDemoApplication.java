package pe.edu.uni.fiee.prestamosequiposredgrupo5;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class PrestamosDemoApplication extends Application {
    @Override public void start(Stage stage) throws Exception {
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("prestamos.fxml")),780,650));
        stage.setTitle("UNI-FIEE | Gestión de préstamos — Demo");stage.show();
    }
    public static void main(String[] args){launch(args);}
}
