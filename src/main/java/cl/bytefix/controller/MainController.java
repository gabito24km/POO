package cl.bytefix.controller;

import cl.bytefix.dao.EquipoDAOImpl;
import cl.bytefix.model.Equipo;
import cl.bytefix.repository.EquipoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TableView<Equipo> tablaEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colMarcaModelo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCosto;
    @FXML private Label lblTotalEquipos;
    @FXML private Label lblTotalValor;

    private EquipoRepository repo;
    private ObservableList<Equipo> listaCompleta;
    private ObservableList<Equipo> listaFiltrada;

    @FXML
    public void initialize() {
        repo = new EquipoRepository(new EquipoDAOImpl());
        listaCompleta = FXCollections.observableArrayList();
        listaFiltrada = FXCollections.observableArrayList();

        // Configurar columnas
        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipoEquipo()));
        colMarcaModelo.setCellValueFactory(dato -> new SimpleStringProperty(
                dato.getValue().getMarca() + " " + dato.getValue().getModelo()));
        colCliente.setCellValueFactory(dato -> new SimpleStringProperty(
                dato.getValue().getCliente().getNombreCompleto() + " (" + dato.getValue().getCliente().getRut() + ")"));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(dato -> new SimpleStringProperty(
                "$" + String.format("%.0f", dato.getValue().calcularCosto())));

        tablaEquipos.setItems(listaFiltrada);

        // Opciones del filtro por tipo
        cbFiltroTipo.getItems().addAll("Todos", "NOTEBOOK", "DESKTOP", "CONSOLA");
        cbFiltroTipo.setValue("Todos");

        // Listeners para búsqueda en tiempo real
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());

        cargarDatos();
    }

    public void cargarDatos() {
        List<Equipo> desdeBD = repo.obtenerTodos();
        listaCompleta.setAll(desdeBD);
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cbFiltroTipo.getValue();

        listaFiltrada.clear();
        double sumaCostos = 0;

        for (Equipo eq : listaCompleta) {
            boolean coincideTexto = texto.isEmpty()
                    || eq.getCodigoOrden().toLowerCase().contains(texto)
                    || eq.getCliente().getRut().toLowerCase().contains(texto);

            boolean coincideTipo = "Todos".equals(tipoSeleccionado)
                    || eq.getTipoEquipo().equals(tipoSeleccionado);

            if (coincideTexto && coincideTipo) {
                listaFiltrada.add(eq);
                sumaCostos += eq.calcularCosto();
            }
        }

        lblTotalEquipos.setText("Equipos registrados: " + listaFiltrada.size());
        lblTotalValor.setText("Total estimado: $" + String.format("%.0f", sumaCostos));
    }

    @FXML
    private void abrirFormularioNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void abrirFormularioEditar() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Aviso", "Selecciona un equipo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void abrirFormulario(Equipo equipoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/bytefix/view/formulario_view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/cl/bytefix/css/styles.css").toExternalForm());

            FormularioController controller = loader.getController();
            controller.setDatos(repo, this, equipoEditar);

            Stage stage = new Stage();
            stage.setTitle(equipoEditar == null ? "Nuevo Equipo" : "Editar Equipo");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarSeleccionado() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Aviso", "Selecciona un equipo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar equipo " + seleccionado.getCodigoOrden() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            if (repo.borrar(seleccionado.getCodigoOrden())) {
                cargarDatos();
            } else {
                mostrarAlerta("Error", "No se pudo eliminar el equipo de la base de datos.");
            }
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}