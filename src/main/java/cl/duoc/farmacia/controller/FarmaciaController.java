
package cl.duoc.farmacia.controller;

import cl.duoc.farmacia.dao.FarmaciaDAOImpl;
import cl.duoc.farmacia.model.Medicamento;
import cl.duoc.farmacia.model.InsumoMedico;
import cl.duoc.farmacia.repository.FarmaciaRepository;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableCell;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class FarmaciaController {

    private FarmaciaRepository repository;

    // =========================
    // MEDICAMENTOS
    // =========================

    @FXML private TextField txtBuscar;
    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Medicamento> tablaMedicamentos;
    @FXML private TableColumn<Medicamento, String> colCodigo;
    @FXML private TableColumn<Medicamento, String> colNombre;
    @FXML private TableColumn<Medicamento, String> colUnidad;
    @FXML private TableColumn<Medicamento, Integer> colStock;
    @FXML private TableColumn<Medicamento, String> colEstado;

    // =========================
    // INSUMOS
    // =========================

    @FXML private TextField txtBuscarInsumo;
    @FXML private TableView<InsumoMedico> tablaInsumos;
    @FXML private TableColumn<InsumoMedico, String> colCodigoInsumo;
    @FXML private TableColumn<InsumoMedico, String> colNombreInsumo;
    @FXML private TableColumn<InsumoMedico, String> colDescripcionInsumo;
    @FXML private TableColumn<InsumoMedico, String> colUnidadInsumo;

    @FXML
    public void initialize() {

        repository = new FarmaciaRepository(new FarmaciaDAOImpl());

        configurarTablaMedicamentos();
        configurarTablaInsumos();

        cargarMedicamentos();
        cargarInsumos();

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) ->
                        tablaMedicamentos.setItems(
                                FXCollections.observableArrayList(
                                        repository.buscarMedicamentos(nuevo)
                                )
                        )
        );

        txtBuscarInsumo.textProperty().addListener(
                (observable, anterior, nuevo) ->
                        tablaInsumos.setItems(
                                FXCollections.observableArrayList(
                                        repository.buscarInsumos(nuevo)
                                )
                        )
        );
    }

    private void configurarTablaMedicamentos() {

        tablaMedicamentos.setPlaceholder(
                new Label("No hay medicamentos registrados.")
        );

        colCodigo.setCellValueFactory(
                new PropertyValueFactory<>("codigo")
        );

        colNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        colUnidad.setCellValueFactory(
                new PropertyValueFactory<>("unidadMedida")
        );

        colStock.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(
                        repository.obtenerStock(
                                cellData.getValue().getId()
                        )
                )
        );

        colEstado.setCellValueFactory(cellData -> {

            int stock = repository.obtenerStock(
                    cellData.getValue().getId()
            );

            return new ReadOnlyObjectWrapper<>(
                    stock > 0 ? "Disponible" : "Sin stock"
            );
        });

        colEstado.setCellFactory(column -> new TableCell<>() {

            @Override
            protected void updateItem(String estado, boolean empty) {

                super.updateItem(estado, empty);

                if (empty || estado == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(estado);

                    if (estado.equals("Disponible")) {
                        setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    private void configurarTablaInsumos() {

        tablaInsumos.setPlaceholder(
                new Label("No hay insumos médicos registrados.")
        );

        colCodigoInsumo.setCellValueFactory(
                new PropertyValueFactory<>("codigo")
        );

        colNombreInsumo.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        colDescripcionInsumo.setCellValueFactory(
                new PropertyValueFactory<>("descripcion")
        );

        colUnidadInsumo.setCellValueFactory(
                new PropertyValueFactory<>("unidadMedida")
        );
    }

    private void cargarMedicamentos() {

        tablaMedicamentos.setItems(
                FXCollections.observableArrayList(
                        repository.obtenerMedicamentos()
                )
        );

        tablaMedicamentos.refresh();
    }

    private void cargarInsumos() {

        tablaInsumos.setItems(
                FXCollections.observableArrayList(
                        repository.obtenerInsumos()
                )
        );

        tablaInsumos.refresh();
    }

    // =========================
    // FORMULARIOS MEDICAMENTOS
    // =========================

    @FXML
    private void abrirFormularioRegistro() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/farmacia/view/RegistroMedicamentoView.fxml"
                    )
            );

            Parent root = loader.load();

            RegistroMedicamentoController controller = loader.getController();
            controller.setRepository(repository);

            Stage ventana = new Stage();
            ventana.setTitle("Registrar medicamento");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            cargarMedicamentos();

        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario de medicamentos.");
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirFormularioLote() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/farmacia/view/RegistroLoteView.fxml"
                    )
            );

            Parent root = loader.load();

            RegistroLoteController controller = loader.getController();
            controller.setRepository(repository);
            controller.cargarMedicamentos();

            Stage ventana = new Stage();
            ventana.setTitle("Registrar ingreso de medicamentos");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            cargarMedicamentos();

        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario de lotes.");
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirFormularioEdicion() {

        Medicamento seleccionado =
                tablaMedicamentos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAdvertencia("Debe seleccionar un medicamento para editarlo.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/farmacia/view/RegistroMedicamentoView.fxml"
                    )
            );

            Parent root = loader.load();

            RegistroMedicamentoController controller = loader.getController();
            controller.setRepository(repository);
            controller.setMedicamentoEditar(seleccionado);

            Stage ventana = new Stage();
            ventana.setTitle("Editar medicamento");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            cargarMedicamentos();

        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario de edición.");
            e.printStackTrace();
        }
    }

    @FXML
    private void eliminarMedicamento() {

        Medicamento seleccionado =
                tablaMedicamentos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAdvertencia("Debe seleccionar un medicamento para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar medicamento");
        confirmacion.setContentText(
                "¿Está seguro de eliminar " + seleccionado.getNombre() + "?"
        );

        confirmacion.showAndWait().ifPresent(respuesta -> {

            if (respuesta == ButtonType.OK) {

                repository.eliminarMedicamento(seleccionado.getId());
                cargarMedicamentos();

                mostrarInformacion("El medicamento fue eliminado correctamente.");
            }
        });
    }

    @FXML
    private void abrirConsultaLotes() {

        Medicamento seleccionado =
                tablaMedicamentos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAdvertencia(
                    "Debe seleccionar un medicamento para consultar sus lotes."
            );
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/farmacia/view/ConsultarLotesView.fxml"
                    )
            );

            Parent root = loader.load();

            ConsultarLotesController controller = loader.getController();
            controller.setRepository(repository);
            controller.setMedicamento(seleccionado);
            controller.cargarLotes();

            Stage ventana = new Stage();
            ventana.setTitle("Consultar lotes del medicamento");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

        } catch (IOException e) {
            mostrarError("No fue posible abrir la consulta de lotes.");
            e.printStackTrace();
        }
    }

    // =========================
    // FORMULARIOS INSUMOS
    // =========================

    @FXML
    private void abrirFormularioRegistroInsumo() {
        abrirFormularioInsumo(null);
    }

    @FXML
    private void abrirFormularioEdicionInsumo() {

        InsumoMedico seleccionado =
                tablaInsumos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAdvertencia("Debe seleccionar un insumo para editarlo.");
            return;
        }

        abrirFormularioInsumo(seleccionado);
    }

    private void abrirFormularioInsumo(InsumoMedico insumo) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/farmacia/view/RegistroInsumoView.fxml"
                    )
            );

            Parent root = loader.load();

            RegistroInsumoController controller = loader.getController();
            controller.setRepository(repository);

            if (insumo != null) {
                controller.setInsumoEditar(insumo);
            }

            Stage ventana = new Stage();
            ventana.setTitle(
                    insumo == null ? "Registrar insumo médico" : "Editar insumo médico"
            );
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            cargarInsumos();

        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario de insumos.");
            e.printStackTrace();
        }
    }

    @FXML
    private void eliminarInsumo() {

        InsumoMedico seleccionado =
                tablaInsumos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAdvertencia("Debe seleccionar un insumo para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar insumo médico");
        confirmacion.setContentText(
                "¿Está seguro de eliminar " + seleccionado.getNombre() + "?"
        );

        confirmacion.showAndWait().ifPresent(respuesta -> {

            if (respuesta == ButtonType.OK) {

                repository.eliminarInsumo(seleccionado.getId());
                cargarInsumos();

                mostrarInformacion("El insumo médico fue eliminado correctamente.");
            }
        });
    }

    // =========================
    // ALERTAS
    // =========================

    private void mostrarAdvertencia(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Atención");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInformacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Operación exitosa");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
