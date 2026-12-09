package cl.duoc.ironfit.controller;

import cl.duoc.ironfit.dao.PersistenciaException;
import cl.duoc.ironfit.model.*;
import cl.duoc.ironfit.repository.PlanRepository;
import cl.duoc.ironfit.repository.SocioRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

/**
 * Controlador de la vista principal. Solo interactúa con los Repository
 * (PlanRepository y SocioRepository); el DAO concreto se inyecta al construirlos.
 */
public class PlanesController {

    private final PlanRepository planRepo;
    private final SocioRepository socioRepo;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // Los Repository llegan inyectados desde App (el controlador no conoce el DAO concreto)
    public PlanesController(PlanRepository planRepo, SocioRepository socioRepo) {
        this.planRepo = planRepo;
        this.socioRepo = socioRepo;
    }

    @FXML private ComboBox<String> cbTipoPlan;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Socio> cbSocio;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<String> cbObjetivo;
    @FXML private ComboBox<EstadoPlan> cbEstado;

    @FXML private TextField txtZonas;
    @FXML private TextField txtEvaluaciones;
    @FXML private TextField txtClasesSemanales;
    @FXML private ComboBox<String> cbDisciplina;
    @FXML private TextField txtSesionesMensuales;
    @FXML private ComboBox<String> cbEspecialidad;

    @FXML private TextField txtBuscar;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private TableView<PlanEntrenamiento> tabla;
    @FXML private TableColumn<PlanEntrenamiento, String> colCodigo;
    @FXML private TableColumn<PlanEntrenamiento, String> colTipo;
    @FXML private TableColumn<PlanEntrenamiento, String> colSocio;
    @FXML private TableColumn<PlanEntrenamiento, Integer> colDuracion;
    @FXML private TableColumn<PlanEntrenamiento, String> colObjetivo;
    @FXML private TableColumn<PlanEntrenamiento, String> colDetalle;
    @FXML private TableColumn<PlanEntrenamiento, String> colEstado;
    @FXML private TableColumn<PlanEntrenamiento, String> colValorMensual;
    @FXML private TableColumn<PlanEntrenamiento, String> colRenovacion;
    @FXML private Label lblMensaje;

    // Colección observable que respalda la tabla + vista filtrada para la búsqueda
    private final ObservableList<PlanEntrenamiento> datos = FXCollections.observableArrayList();
    private final FilteredList<PlanEntrenamiento> filtrados = new FilteredList<>(datos, p -> true);

    private PlanEntrenamiento planEnEdicion;

    @FXML
    private void initialize() {
        cbTipoPlan.setItems(FXCollections.observableArrayList(
                PlanSalaMaquinas.TIPO,
                PlanClasesGrupales.TIPO,
                PlanEntrenamientoPersonalizado.TIPO
        ));
        cbTipoPlan.valueProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());

        cbObjetivo.setItems(FXCollections.observableArrayList(PlanEntrenamiento.OBJETIVOS_VALIDOS));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoPlan.values()));
        cbDisciplina.setItems(FXCollections.observableArrayList(PlanClasesGrupales.DISCIPLINAS_VALIDAS));
        cbEspecialidad.setItems(FXCollections.observableArrayList(PlanEntrenamientoPersonalizado.ESPECIALIDADES_VALIDAS));

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().toString()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionMeses()));
        colObjetivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getObjetivoPrincipal()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleEspecifico()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getDescripcion()));
        // Polimorfismo: cada subtipo calcula su propio valor mensual
        colValorMensual.setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().calcularValorMensual())));
        colRenovacion.setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().calcularMontoRenovacion())));

        SortedList<PlanEntrenamiento> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        tabla.setPlaceholder(new Label("No hay planes registrados. Registra un socio primero si la lista está vacía."));

        // Filtrado dinámico en tiempo real, sin botón de confirmación
        txtBuscar.textProperty().addListener((obs, ant, texto) -> {
            String criterio = texto == null ? "" : texto.trim().toLowerCase();
            filtrados.setPredicate(p -> criterio.isEmpty()
                    || p.getCodigo().toLowerCase().contains(criterio)
                    || p.getTipo().toLowerCase().contains(criterio)
                    || p.getSocio().toString().toLowerCase().contains(criterio)
                    || p.getObjetivoPrincipal().toLowerCase().contains(criterio)
                    || p.getEstado().getDescripcion().toLowerCase().contains(criterio));
        });

        cargarSocios();
        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onAbrirVentanaSocios() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/ironfit/view/socios-view.fxml"));
            loader.setControllerFactory(tipo -> new SociosController(socioRepo));
            Parent root = loader.load();

            // Transferencia de datos entre controladores: el controlador secundario nos
            // avisa (callback) cuando guarda un socio, y lo dejamos seleccionado en el combo.
            SociosController sociosController = loader.getController();
            sociosController.setAlGuardarSocio(socio -> {
                cargarSocios();
                seleccionarSocioPorRut(socio.getRut());
            });

            Stage stage = new Stage();
            stage.setTitle("Gimnasio IronFit - Gestión de Socios");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            // Al cerrar la ventana de socios, refrescamos el ComboBox y la tabla
            cargarSocios();
            cargarTabla();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de socios: " + e.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
        PlanEntrenamiento plan;
        try {
            plan = crearPlanDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            boolean esNuevo = planEnEdicion == null;
            if (esNuevo) {
                planRepo.registrar(plan);
            } else {
                planRepo.actualizar(plan);
            }
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Plan " + plan.getCodigo() + (esNuevo ? " registrado correctamente." : " actualizado correctamente."));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        PlanEntrenamiento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un plan de la tabla para editar.");
            return;
        }
        planEnEdicion = seleccionado;

        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        cbTipoPlan.setValue(seleccionado.getTipo());
        cbTipoPlan.setDisable(true);
        seleccionarSocioPorRut(seleccionado.getSocio().getRut());

        txtDuracion.setText(String.valueOf(seleccionado.getDuracionMeses()));
        cbObjetivo.setValue(seleccionado.getObjetivoPrincipal());
        cbEstado.setValue(seleccionado.getEstado());

        if (seleccionado instanceof PlanSalaMaquinas sala) {
            txtZonas.setText(String.valueOf(sala.getZonasHabilitadas()));
            txtEvaluaciones.setText(String.valueOf(sala.getEvaluacionesFisicas()));
        } else if (seleccionado instanceof PlanClasesGrupales grup) {
            txtClasesSemanales.setText(String.valueOf(grup.getClasesSemanales()));
            cbDisciplina.setValue(grup.getDisciplina());
        } else if (seleccionado instanceof PlanEntrenamientoPersonalizado pers) {
            txtSesionesMensuales.setText(String.valueOf(pers.getSesionesMensuales()));
            cbEspecialidad.setValue(pers.getEspecialidad());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando plan " + seleccionado.getCodigo() + ". El código y el tipo son inmutables.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        PlanEntrenamiento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un plan de la tabla para eliminar.");
            return;
        }
        try {
            planRepo.eliminar(seleccionado.getCodigo());
            if (planEnEdicion != null && planEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Plan " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private PlanEntrenamiento crearPlanDesdeFormulario() {
        String tipo = cbTipoPlan.getValue();
        if (tipo == null) throw new IllegalArgumentException("Selecciona el tipo de plan.");

        Socio socio = cbSocio.getValue();
        if (socio == null) throw new IllegalArgumentException("Selecciona un socio (o créalo en 'Gestionar Socios').");

        String codigo = txtCodigo.getText();
        int duracion = leerEntero(txtDuracion.getText(), "La duración debe ser un número entero entre 1 y 12.");
        String objetivo = cbObjetivo.getValue();
        if (objetivo == null) throw new IllegalArgumentException("Selecciona el objetivo principal.");
        EstadoPlan estado = cbEstado.getValue();
        if (estado == null) throw new IllegalArgumentException("Selecciona el estado del plan.");

        if (PlanSalaMaquinas.TIPO.equals(tipo)) {
            int zonas = leerEntero(txtZonas.getText(), "Las zonas habilitadas deben ser un entero entre 1 y 4.");
            int evals = leerEntero(txtEvaluaciones.getText(), "Las evaluaciones físicas deben ser un entero entre 0 y 4.");
            return new PlanSalaMaquinas(codigo, socio, duracion, objetivo, estado, zonas, evals);
        } else if (PlanClasesGrupales.TIPO.equals(tipo)) {
            int clases = leerEntero(txtClasesSemanales.getText(), "Las clases semanales deben ser un entero entre 2 y 7.");
            if (cbDisciplina.getValue() == null) throw new IllegalArgumentException("Selecciona la disciplina.");
            return new PlanClasesGrupales(codigo, socio, duracion, objetivo, estado, clases, cbDisciplina.getValue());
        } else {
            int sesiones = leerEntero(txtSesionesMensuales.getText(), "Las sesiones mensuales deben ser un entero entre 4 y 20.");
            if (cbEspecialidad.getValue() == null) throw new IllegalArgumentException("Selecciona la especialidad.");
            return new PlanEntrenamientoPersonalizado(codigo, socio, duracion, objetivo, estado, sesiones, cbEspecialidad.getValue());
        }
    }

    private void cargarSocios() {
        try {
            String rutPrevio = cbSocio.getValue() != null ? cbSocio.getValue().getRut() : null;
            cbSocio.setItems(FXCollections.observableArrayList(socioRepo.listar()));
            if (rutPrevio != null) {
                seleccionarSocioPorRut(rutPrevio);
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarSocioPorRut(String rut) {
        for (Socio s : cbSocio.getItems()) {
            if (s.getRut().equals(rut)) {
                cbSocio.setValue(s);
                return;
            }
        }
    }

    private void cargarTabla() {
        try {
            datos.setAll(planRepo.listar());
        } catch (PersistenciaException e) {
            datos.clear();
            mostrarError("Error al leer los planes: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipoPlan.getValue();
        boolean esSala = PlanSalaMaquinas.TIPO.equals(tipo);
        boolean esGrup = PlanClasesGrupales.TIPO.equals(tipo);
        boolean esPers = PlanEntrenamientoPersonalizado.TIPO.equals(tipo);

        txtZonas.setDisable(!esSala);
        txtEvaluaciones.setDisable(!esSala);
        txtClasesSemanales.setDisable(!esGrup);
        cbDisciplina.setDisable(!esGrup);
        txtSesionesMensuales.setDisable(!esPers);
        cbEspecialidad.setDisable(!esPers);
    }

    private void limpiarFormulario() {
        planEnEdicion = null;
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        cbTipoPlan.setDisable(false);
        cbTipoPlan.setValue(null);
        cbSocio.setValue(null);
        txtDuracion.clear();
        cbObjetivo.setValue(null);
        cbEstado.setValue(EstadoPlan.PENDIENTE_PAGO);

        txtZonas.clear();
        txtEvaluaciones.clear();
        txtClasesSemanales.clear();
        cbDisciplina.setValue(null);
        txtSesionesMensuales.clear();
        cbEspecialidad.setValue(null);

        btnRegistrar.setText("Registrar Plan");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private String formatearMoneda(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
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
