package cl.duoc.ironfit.controller;

import cl.duoc.ironfit.dao.PersistenciaException;
import cl.duoc.ironfit.model.Socio;
import cl.duoc.ironfit.repository.SocioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.function.Consumer;

/**
 * Controlador de la vista secundaria de socios.
 * Solo habla con el Repository (nunca con el DAO).
 */
public class SociosController {

    // El único colaborador de datos es el Repository (inyectado por constructor desde App).
    private final SocioRepository repositorio;

    public SociosController(SocioRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtBuscar;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private TableView<Socio> tablaSocios;
    @FXML private TableColumn<Socio, String> colRut;
    @FXML private TableColumn<Socio, String> colNombre;
    @FXML private TableColumn<Socio, String> colTelefono;
    @FXML private Label lblMensaje;

    // Colección observable que respalda la tabla + vista filtrada para la búsqueda
    private final ObservableList<Socio> datos = FXCollections.observableArrayList();
    private final FilteredList<Socio> filtrados = new FilteredList<>(datos, s -> true);

    private Socio socioEnEdicion;

    // Callback con el que el controlador principal recibe el socio guardado (transferencia de datos)
    private Consumer<Socio> alGuardarSocio;

    public void setAlGuardarSocio(Consumer<Socio> alGuardarSocio) {
        this.alGuardarSocio = alGuardarSocio;
    }

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));

        SortedList<Socio> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaSocios.comparatorProperty());
        tablaSocios.setItems(ordenados);
        tablaSocios.setPlaceholder(new Label("No hay socios registrados."));

        // Filtrado dinámico: se recalcula en cada cambio del campo de búsqueda
        txtBuscar.textProperty().addListener((obs, ant, texto) -> {
            String criterio = texto == null ? "" : texto.trim().toLowerCase();
            filtrados.setPredicate(s -> criterio.isEmpty()
                    || s.getRut().toLowerCase().contains(criterio)
                    || s.getNombreCompleto().toLowerCase().contains(criterio)
                    || s.getTelefono().contains(criterio));
        });

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onGuardar() {
        Socio socio;
        try {
            socio = new Socio(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            boolean esNuevo = socioEnEdicion == null;
            if (esNuevo) {
                repositorio.registrar(socio);
            } else {
                repositorio.actualizar(socio);
            }
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Socio " + socio.getNombreCompleto() + (esNuevo ? " registrado." : " actualizado."));
            if (alGuardarSocio != null) {
                alGuardarSocio.accept(socio);
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un socio de la tabla para editar.");
            return;
        }
        socioEnEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(seleccionado.getTelefono());

        btnGuardar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando a " + seleccionado.getNombreCompleto() + ".");
    }

    @FXML
    private void onEliminar() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un socio de la tabla para eliminar.");
            return;
        }
        try {
            repositorio.eliminar(seleccionado.getRut());
            if (socioEnEdicion != null && socioEnEdicion.getRut().equals(seleccionado.getRut())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Socio eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onVolver() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }

    private void cargarTabla() {
        try {
            datos.setAll(repositorio.listar());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void limpiarFormulario() {
        socioEnEdicion = null;
        txtRut.setDisable(false);
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        btnGuardar.setText("Registrar Socio");
        btnCancelar.setDisable(true);
        tablaSocios.getSelectionModel().clearSelection();
    }

    private void mostrarExito(String msg) { mostrarMensaje(msg, "#eef5ec", "#a9cfa1", "#1e4620"); }
    private void mostrarInfo(String msg) { mostrarMensaje(msg, "#eef3f8", "#a8c1d9", "#1f3a56"); }
    private void mostrarError(String msg) { mostrarMensaje(msg, "#fbeeee", "#e0a3a3", "#8a1f1f"); }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
