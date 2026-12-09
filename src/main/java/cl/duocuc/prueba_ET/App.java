package cl.duocuc.prueba_ET;

import cl.duocuc.prueba_ET.controller.PlanesController;
import cl.duocuc.prueba_ET.dao.PlanEntrenamientoDAO;
import cl.duocuc.prueba_ET.dao.PlanEntrenamientoDAOImpl;
import cl.duocuc.prueba_ET.dao.SocioDAO;
import cl.duocuc.prueba_ET.dao.SocioDAOImpl;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import cl.duocuc.prueba_ET.repository.PlanRepository;
import cl.duocuc.prueba_ET.repository.SocioRepository;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        PlanEntrenamientoDAO planDao = new PlanEntrenamientoDAOImpl();
        SocioDAO socioDao = new SocioDAOImpl();
        PlanRepository planRepo = new PlanRepository(planDao);
        SocioRepository socioRepo = new SocioRepository(socioDao);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/ironfit/view/planes-view.fxml"));
        loader.setControllerFactory(tipo -> new PlanesController(planRepo, socioRepo));
        Parent root = loader.load();

        stage.setTitle("Gimnasio IronFit - Gestión de Planes");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
