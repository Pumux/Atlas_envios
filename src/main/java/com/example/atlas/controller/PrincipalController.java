package com.example.atlas.controller;

import com.example.atlas.dao.EnvioDAOImpl;
import com.example.atlas.model.Envio;
import com.example.atlas.model.EnvioFragil;
import com.example.atlas.model.Repositorio;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class PrincipalController implements Initializable {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Envio> tablaEnvios;
    @FXML private TableColumn<Envio, String> colCodigo;
    @FXML private TableColumn<Envio, String> colTipo;
    @FXML private TableColumn<Envio, String> colCliente;
    @FXML private TableColumn<Envio, String> colDestino;
    @FXML private TableColumn<Envio, String> colEstado;
    @FXML private TableColumn<Envio, Double> colCosto;

    private final Repositorio repositorio = new Repositorio(new EnvioDAOImpl());
    private final ObservableList<Envio> listaEnvios = FXCollections.observableArrayList();
    private List<Envio> todosLosEnvios;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colDestino.setCellValueFactory(new PropertyValueFactory<>("destino"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(
                (cell.getValue() instanceof EnvioFragil) ? "FRAGIL" : "ESTANDAR"
        ));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCliente().getNombre()
        ));
        colCosto.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().calcularCosto()
        ).asObject());

        tablaEnvios.setItems(listaEnvios);
        cargarEnvios();

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarEnvios(newVal));
    }

    private void cargarEnvios() {
        todosLosEnvios = repositorio.obtenerTodos();
        filtrarEnvios(txtBuscar.getText());
    }

    private void filtrarEnvios(String filtro) {
        String texto = (filtro == null) ? "" : filtro.trim().toLowerCase();
        listaEnvios.clear();
        for (Envio envio : todosLosEnvios) {
            boolean coincideCodigo = envio.getCodigo().toLowerCase().contains(texto);
            boolean coincideCliente = envio.getCliente().getNombre().toLowerCase().contains(texto);
            if (texto.isEmpty() || coincideCodigo || coincideCliente) {
                listaEnvios.add(envio);
            }
        }
    }

    @FXML
    private void abrirNuevoEnvio() {
        abrirFormulario(null);
    }

    @FXML
    private void abrirEditarEnvio() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Selecciona un envío de la tabla para editar.", Alert.AlertType.WARNING);
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void abrirFormulario(Envio envioEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/atlas/views/formulario.fxml"));
            Stage modal = new Stage();
            modal.setTitle(envioEditar == null ? "Nuevo Envío" : "Editar Envío");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(new Scene(loader.load()));

            FormularioEnvioController controller = loader.getController();
            controller.setRepositorio(repositorio);
            controller.setEnvioEdicion(envioEditar);

            modal.showAndWait();
            cargarEnvios();
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo abrir el formulario: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void eliminarEnvio() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Selecciona un envío para eliminar.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Deseas eliminar el envío " + seleccionado.getCodigo() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            if (repositorio.eliminarEnvio(seleccionado.getId())) {
                cargarEnvios();
                mostrarAlerta("Eliminado", "El envío fue eliminado.", Alert.AlertType.INFORMATION);
            } else {
                mostrarAlerta("Error", "No se pudo eliminar el envío.", Alert.AlertType.ERROR);
            }
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}