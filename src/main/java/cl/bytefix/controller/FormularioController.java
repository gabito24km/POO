package cl.bytefix.controller;

import cl.bytefix.model.*;
import cl.bytefix.repository.EquipoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<EstadoEquipo> cbEstado;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    @FXML private TextField txtPulgadas;
    @FXML private CheckBox chkCargador;
    @FXML private TextField txtWatts;
    @FXML private ComboBox<String> cbGabinete;
    @FXML private TextField txtGb;
    @FXML private TextField txtControles;

    private EquipoRepository repo;
    private MainController mainController;
    private Equipo equipoEditar;

    @FXML
    public void initialize() {
        cbTipo.getItems().addAll("NOTEBOOK", "DESKTOP", "CONSOLA");
        cbTipo.setValue("NOTEBOOK");
        cbEstado.getItems().addAll(EstadoEquipo.values());
        cbEstado.setValue(EstadoEquipo.INGRESADO);
        cbGabinete.getItems().addAll("Torre", "Mini ITX", "Gamer");
        cbGabinete.setValue("Torre");

        cbTipo.valueProperty().addListener((obs, viejo, nuevo) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();
    }

    public void setDatos(EquipoRepository repo, MainController mainController, Equipo equipoEditar) {
        this.repo = repo;
        this.mainController = mainController;
        this.equipoEditar = equipoEditar;

        if (equipoEditar != null) {
            txtCodigo.setText(equipoEditar.getCodigoOrden());
            txtCodigo.setDisable(true); // El ID no se puede editar
            cbTipo.setValue(equipoEditar.getTipoEquipo());
            cbTipo.setDisable(true);
            txtMarca.setText(equipoEditar.getMarca());
            txtModelo.setText(equipoEditar.getModelo());
            txtAnio.setText(String.valueOf(equipoEditar.getAnioCompra()));
            cbEstado.setValue(equipoEditar.getEstado());

            txtRut.setText(equipoEditar.getCliente().getRut());
            txtNombreCliente.setText(equipoEditar.getCliente().getNombreCompleto());
            txtTelefono.setText(equipoEditar.getCliente().getTelefono());

            if (equipoEditar instanceof Notebook) {
                Notebook nb = (Notebook) equipoEditar;
                txtPulgadas.setText(String.valueOf(nb.getPantallaPulgadas()));
                chkCargador.setSelected(nb.isIncluyeCargador());
            } else if (equipoEditar instanceof Desktop) {
                Desktop pc = (Desktop) equipoEditar;
                txtWatts.setText(String.valueOf(pc.getWattsFuente()));
                cbGabinete.setValue(pc.getTipoGabinete());
            } else if (equipoEditar instanceof Consola) {
                Consola co = (Consola) equipoEditar;
                txtGb.setText(String.valueOf(co.getAlmacenamientoGb()));
                txtControles.setText(String.valueOf(co.getCantidadControles()));
            }
            actualizarCamposPorTipo();
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esNb = "NOTEBOOK".equals(tipo);
        boolean esPc = "DESKTOP".equals(tipo);
        boolean esCo = "CONSOLA".equals(tipo);

        txtPulgadas.setDisable(!esNb);
        chkCargador.setDisable(!esNb);
        txtWatts.setDisable(!esPc);
        cbGabinete.setDisable(!esPc);
        txtGb.setDisable(!esCo);
        txtControles.setDisable(!esCo);
    }

    @FXML
    private void guardar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            if (!codigo.matches("ORD-\\d{4}")) {
                mostrarAlerta("El código debe tener el formato ORD-0001.");
                return;
            }
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            if (marca.isEmpty() || modelo.isEmpty() || anio < 2010 || anio > 2026) {
                mostrarAlerta("Revisa marca, modelo y año (2010 a 2026).");
                return;
            }

            String rut = txtRut.getText().trim();
            String nombre = txtNombreCliente.getText().trim();
            String telefono = txtTelefono.getText().trim();
            if (rut.isEmpty() || nombre.isEmpty() || !telefono.matches("\\d{9}")) {
                mostrarAlerta("Revisa los datos del cliente (teléfono de 9 dígitos).");
                return;
            }

            Cliente cliente = new Cliente(rut, nombre, telefono);
            EstadoEquipo estado = cbEstado.getValue();
            String tipo = cbTipo.getValue();
            Equipo eq;

            if ("NOTEBOOK".equals(tipo)) {
                double pulgadas = Double.parseDouble(txtPulgadas.getText().trim());
                if (pulgadas < 11 || pulgadas > 18) {
                    mostrarAlerta("Las pulgadas deben estar entre 11 y 18.");
                    return;
                }
                eq = new Notebook(codigo, marca, modelo, anio, estado, cliente, pulgadas, chkCargador.isSelected());
            } else if ("DESKTOP".equals(tipo)) {
                int watts = Integer.parseInt(txtWatts.getText().trim());
                if (watts < 300 || watts > 1600) {
                    mostrarAlerta("La fuente debe ser entre 300 y 1600 watts.");
                    return;
                }
                eq = new Desktop(codigo, marca, modelo, anio, estado, cliente, watts, cbGabinete.getValue());
            } else {
                int gb = Integer.parseInt(txtGb.getText().trim());
                int controles = Integer.parseInt(txtControles.getText().trim());
                if (gb < 64 || gb > 4000 || controles < 0 || controles > 4) {
                    mostrarAlerta("Revisa almacenamiento (64-4000 GB) y controles (0-4).");
                    return;
                }
                eq = new Consola(codigo, marca, modelo, anio, estado, cliente, gb, controles);
            }

            boolean ok = (equipoEditar == null) ? repo.guardar(eq) : repo.editar(eq);
            if (ok) {
                mainController.cargarDatos();
                cerrar();
            } else {
                mostrarAlerta("No se pudo guardar en la base de datos. Revisa que el cliente exista en la tabla CLIENTE.");
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Ingresa números válidos en los campos numéricos.");
        }
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}