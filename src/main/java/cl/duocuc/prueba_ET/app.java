package cl.duoc.ironfit;

import cl.duoc.ironfit.controller.PlanesController;
import cl.duoc.ironfit.dao.PlanEntrenamientoDAO;
import cl.duoc.ironfit.dao.PlanEntrenamientoDAOImpl;
import cl.duoc.ironfit.dao.SocioDAO;
import cl.duoc.ironfit.dao.SocioDAOImpl;
import cl.duoc.ironfit.repository.PlanRepository;
import cl.duoc.ironfit.repository.SocioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de JavaFX (ciclo de vida: launch() -> start(Stage)).
 * Es también la "raíz de composición": aquí se elige la implementación concreta
 * del DAO y se inyecta en los Repository, que a su vez se inyectan en el controlador.
 */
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
