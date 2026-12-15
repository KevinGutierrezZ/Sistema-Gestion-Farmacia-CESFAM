package cl.duoc.farmacia.controller;

import cl.duoc.farmacia.model.InsumoMedico;
import cl.duoc.farmacia.repository.FarmaciaRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegistroInsumoController {

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtUnidadMedida;

    private FarmaciaRepository repository;
    private InsumoMedico insumoEditar;

    public void setRepository(FarmaciaRepository repository) {
        this.repository = repository;
    }

    public void setInsumoEditar(InsumoMedico insumo) {
        this.insumoEditar = insumo;

        txtCodigo.setText(insumo.getCodigo());
        txtNombre.setText(insumo.getNombre());
        txtDescripcion.setText(insumo.getDescripcion());
        txtUnidadMedida.setText(insumo.getUnidadMedida());
    }

    @FXML
    private void guardarInsumo() {

        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            String unidad = txtUnidadMedida.getText().trim();

            if (insumoEditar == null) {
                repository.registrarInsumo(
                        codigo, nombre, descripcion, unidad
                );
            } else {
                repository.editarInsumo(
                        insumoEditar.getId(),
                        codigo, nombre, descripcion, unidad
                );
            }

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Operación exitosa");
            alerta.setHeaderText(null);
            alerta.setContentText(
                    insumoEditar == null
                            ? "Insumo registrado correctamente."
                            : "Insumo actualizado correctamente."
            );
            alerta.showAndWait();

            cerrarVentana();

        } catch (IllegalArgumentException e) {

            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Datos inválidos");
            alerta.setHeaderText(null);
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }

    @FXML
    private void cerrarVentana() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }
}
