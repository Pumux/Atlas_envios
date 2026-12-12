package com.example.atlas.controller;

import com.example.atlas.model.Cliente;
import com.example.atlas.model.Envio;
import com.example.atlas.model.EnvioEstandar;
import com.example.atlas.model.EnvioFragil;
import com.example.atlas.model.Repositorio;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class FormularioEnvioController implements Initializable {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDestino;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtDiasEstimados;
    @FXML private CheckBox chkRetiroSucursal;
    @FXML private TextField txtNivelCuidado;
    @FXML private CheckBox chkCajaMadera;

    private Repositorio repositorio;
    private Envio envioEdicion;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbTipo.setItems(FXCollections.observableArrayList("ESTANDAR", "FRAGIL"));
        cmbEstado.setItems(FXCollections.observableArrayList("CREADO", "EN_TRANSITO", "ENTREGADO"));
        cmbEstado.setValue("CREADO");

        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));
        actualizarCamposPorTipo(null);
    }

    public void setRepositorio(Repositorio repositorio) {
        this.repositorio = repositorio;
        cargarClientes();
    }

    public void setEnvioEdicion(Envio envio) {
        this.envioEdicion = envio;
        if (envio == null) {
            return;
        }

        txtCodigo.setText(envio.getCodigo());
        txtCodigo.setDisable(true);
        txtDestino.setText(envio.getDestino());
        txtPeso.setText(String.valueOf(envio.getPesoKg()));
        cmbEstado.setValue(envio.getEstado());

        for (Cliente c : cmbCliente.getItems()) {
            if (c.getId() == envio.getCliente().getId()) {
                cmbCliente.setValue(c);
                break;
            }
        }

        if (envio instanceof EnvioFragil fragil) {
            cmbTipo.setValue("FRAGIL");
            cmbTipo.setDisable(true);
            txtNivelCuidado.setText(String.valueOf(fragil.getNivelCuidado()));
            chkCajaMadera.setSelected(fragil.isRequiereCajaMadera());
        } else if (envio instanceof EnvioEstandar estandar) {
            cmbTipo.setValue("ESTANDAR");
            cmbTipo.setDisable(true);
            txtDiasEstimados.setText(String.valueOf(estandar.getDiasEstimados()));
            chkRetiroSucursal.setSelected(estandar.isRetiroSucursal());
        }
    }

    private void cargarClientes() {
        if (repositorio != null) {
            cmbCliente.setItems(FXCollections.observableArrayList(repositorio.obtenerClientes()));
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esEstandar = "ESTANDAR".equals(tipo);
        boolean esFragil = "FRAGIL".equals(tipo);

        txtDiasEstimados.setDisable(!esEstandar);
        chkRetiroSucursal.setDisable(!esEstandar);

        txtNivelCuidado.setDisable(!esFragil);
        chkCajaMadera.setDisable(!esFragil);
    }

    @FXML
    private void registrarClienteRapido() {
        TextInputDialog dialogRut = new TextInputDialog();
        dialogRut.setTitle("Nuevo Cliente");
        dialogRut.setHeaderText(null);
        dialogRut.setContentText("RUT del cliente:");
        Optional<String> rutOpt = dialogRut.showAndWait();
        if (rutOpt.isEmpty() || rutOpt.get().trim().isEmpty()) {
            return;
        }

        TextInputDialog dialogNombre = new TextInputDialog();
        dialogNombre.setTitle("Nuevo Cliente");
        dialogNombre.setHeaderText(null);
        dialogNombre.setContentText("Nombre del cliente:");
        Optional<String> nombreOpt = dialogNombre.showAndWait();
        if (nombreOpt.isEmpty() || nombreOpt.get().trim().isEmpty()) {
            return;
        }

        TextInputDialog dialogTel = new TextInputDialog();
        dialogTel.setTitle("Nuevo Cliente");
        dialogTel.setHeaderText(null);
        dialogTel.setContentText("Teléfono:");
        Optional<String> telOpt = dialogTel.showAndWait();
        if (telOpt.isEmpty() || telOpt.get().trim().isEmpty()) {
            return;
        }

        Cliente nuevo = new Cliente(rutOpt.get().trim(), nombreOpt.get().trim(), telOpt.get().trim());
        int idGenerado = repositorio.registrarCliente(nuevo);
        if (idGenerado > 0) {
            nuevo = new Cliente(idGenerado, nuevo.getRut(), nuevo.getNombre(), nuevo.getTelefono());
            cargarClientes();
            cmbCliente.setValue(nuevo);
            mostrarAlerta("Cliente creado", "Cliente registrado correctamente.", Alert.AlertType.INFORMATION);
        } else {
            mostrarAlerta("Error", "No se pudo registrar el cliente (revisa si el RUT ya existe).", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void guardar() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String destino = txtDestino.getText().trim();
        String pesoTexto = txtPeso.getText().trim();
        Cliente cliente = cmbCliente.getValue();
        String tipo = cmbTipo.getValue();
        String estado = cmbEstado.getValue();

        if (!codigo.matches("ENV-\\d{3}")) {
            mostrarAlerta("Código inválido", "El código debe tener el formato ENV-001.", Alert.AlertType.WARNING);
            return;
        }
        if (destino.isEmpty()) {
            mostrarAlerta("Destino requerido", "Ingresa un destino.", Alert.AlertType.WARNING);
            return;
        }
        if (cliente == null) {
            mostrarAlerta("Cliente requerido", "Selecciona o crea un cliente.", Alert.AlertType.WARNING);
            return;
        }
        if (tipo == null || estado == null) {
            mostrarAlerta("Campos incompletos", "Selecciona tipo y estado.", Alert.AlertType.WARNING);
            return;
        }

        double peso;
        try {
            peso = Double.parseDouble(pesoTexto);
            if (peso <= 0) {
                mostrarAlerta("Peso inválido", "El peso debe ser mayor que 0.", Alert.AlertType.WARNING);
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Peso inválido", "Ingresa un número válido para el peso.", Alert.AlertType.WARNING);
            return;
        }

        int idActual = (envioEdicion != null) ? envioEdicion.getId() : 0;
        Envio envioConstruido;

        if ("ESTANDAR".equals(tipo)) {
            int dias;
            try {
                dias = Integer.parseInt(txtDiasEstimados.getText().trim());
                if (dias < 1 || dias > 10) {
                    mostrarAlerta("Días inválidos", "Los días estimados deben estar entre 1 y 10.", Alert.AlertType.WARNING);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Días inválidos", "Ingresa un número entero para los días estimados.", Alert.AlertType.WARNING);
                return;
            }
            envioConstruido = new EnvioEstandar(idActual, codigo, destino, peso, estado, cliente, dias, chkRetiroSucursal.isSelected());
        } else {
            int cuidado;
            try {
                cuidado = Integer.parseInt(txtNivelCuidado.getText().trim());
                if (cuidado < 1 || cuidado > 5) {
                    mostrarAlerta("Nivel inválido", "El nivel de cuidado debe estar entre 1 y 5.", Alert.AlertType.WARNING);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Nivel inválido", "Ingresa un número entero para el nivel de cuidado.", Alert.AlertType.WARNING);
                return;
            }
            envioConstruido = new EnvioFragil(idActual, codigo, destino, peso, estado, cliente, cuidado, chkCajaMadera.isSelected());
        }

        boolean ok = (envioEdicion == null)
                ? repositorio.guardarEnvio(envioConstruido)
                : repositorio.actualizarEnvio(envioConstruido);

        if (ok) {
            cerrarVentana();
        } else {
            mostrarAlerta("Error al guardar", "No se pudo guardar en la base de datos (revisa que el código no esté repetido).", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}