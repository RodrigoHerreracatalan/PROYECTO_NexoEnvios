package cl.duoc.nexoenvios.controller;

<<<<<<< HEAD
import cl.duoc.nexoenvios.dao.*;
=======
import cl.duoc.nexoenvios.dao.ClienteDAO;
import cl.duoc.nexoenvios.dao.EnvioDAO;
import cl.duoc.nexoenvios.dao.PersistenciaException;
>>>>>>> badbd5dbb1663be6957b2e9e2ba6ea4152d99c84
import cl.duoc.nexoenvios.model.Cliente;
import cl.duoc.nexoenvios.model.Envio;
import cl.duoc.nexoenvios.model.EnvioEstandar;
import cl.duoc.nexoenvios.model.EnvioExpress;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.Optional;

public class MainController {

<<<<<<< HEAD

    // DAO
    private final EnvioDAO envioDAO = new MySqlEnvioDAO();
    private final ClienteDAO clienteDAO = new MySqlClienteDAO();
=======
    // DAO
    private EnvioDAO envioDAO;
    private ClienteDAO clienteDAO;
>>>>>>> badbd5dbb1663be6957b2e9e2ba6ea4152d99c84

    // Formulario principal
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipoEnvio;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<String> cbDestino;
    @FXML private TextField txtFecha;

    // Campos de Envío Estándar
    @FXML private GridPane gpEstandar;
    @FXML private ComboBox<String> cbEmbalaje;
    @FXML private CheckBox chkRequiereFirma;

    // Campos de Envío Express
    @FXML private GridPane gpExpress;
    @FXML private ComboBox<String> cbFranjaHoraria;
    @FXML private ComboBox<Integer> cbPrioridad;
    @FXML private CheckBox chkGarantia;

    // Botones del formulario
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnNuevoCliente;

    // Filtros (I3)
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    // Tabla y columnas
    @FXML private TableView<Envio> tablaEnvios;
    @FXML private TableColumn<Envio, String> colCodigo;
    @FXML private TableColumn<Envio, String> colTipo;
    @FXML private TableColumn<Envio, String> colCliente;
    @FXML private TableColumn<Envio, String> colDestino;
    @FXML private TableColumn<Envio, String> colEstado;
    @FXML private TableColumn<Envio, String> colCosto;

    // Botones de la tabla
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    // Mensajes al usuario
    @FXML private Label lblMensaje;

    private Envio envioEnEdicion = null;

    @FXML
    public void initialize() {
        cargarOpcionesComboBox();
        configurarColumnasTabla();
        configurarFiltros();

        tablaEnvios.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            actualizarBotonesTabla(actual);
        });

        limpiarFormulario();
        cargarClientes();
        aplicarFiltros();
    }

    private void cargarOpcionesComboBox() {
        cbTipoEnvio.setItems(FXCollections.observableArrayList("Estándar", "Express"));
        cbDestino.setItems(FXCollections.observableArrayList("Santiago", "Region"));
        cbEmbalaje.setItems(FXCollections.observableArrayList("Caja Estándar", "Bolsa Segura", "Reforzado"));
        cbFranjaHoraria.setItems(FXCollections.observableArrayList(
                "Mañana (09:00-13:00)",
                "Tarde (14:00-18:00)",
                "Noche (19:00-22:00)"
        ));
        cbPrioridad.setItems(FXCollections.observableArrayList(1, 2, 3));

        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Estándar", "Express"));
        cbFiltroTipo.setValue("Todos");
    }

    private void configurarColumnasTabla() {
        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigoSeguimiento()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));

        colCliente.setCellValueFactory(dato -> {
            Cliente c = dato.getValue().getCliente();
            if (c != null) {
                return new SimpleStringProperty(c.toString());
            } else {
                return new SimpleStringProperty("Sin cliente");
            }
        });

        colDestino.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getDestino()));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado()));

        colCosto.setCellValueFactory(dato -> {
            long costoRedondeado = Math.round(dato.getValue().calcularCostoEnvio());
            return new SimpleStringProperty("$" + costoRedondeado);
        });

        tablaEnvios.setPlaceholder(new Label("No hay envíos registrados."));
    }

    private void configurarFiltros() {
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
    }

    @FXML
    private void onTipoEnvioChanged() {
        activarCampos();
    }

    @FXML
    private void onGuardar() {
        try {
            Envio envio = crearEnvio();

            if (envioEnEdicion == null) {
                envioDAO.guardar(envio);
                mostrarExito("Envío " + envio.getCodigoSeguimiento() + " guardado correctamente.");
            } else {
                if (envioEnEdicion.getEstado().equalsIgnoreCase("Entregado")) {
                    mostrarError("No se puede editar un envío que ya fue Entregado.");
                    return;
                }
                envio.setEstado(envioEnEdicion.getEstado());
                envioDAO.actualizar(envio);
                mostrarExito("Envío " + envio.getCodigoSeguimiento() + " actualizado correctamente.");
            }

            limpiarFormulario();
            aplicarFiltros();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Formulario limpiado.");
    }

    @FXML
    private void onNuevoCliente() {
        Dialog<ButtonType> ventana = new Dialog<>();
        ventana.setTitle("Nuevo Cliente");
        ventana.setHeaderText("Ingresa los datos del cliente");

        ButtonType botonGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        ventana.getDialogPane().getButtonTypes().addAll(botonGuardar, ButtonType.CANCEL);

        GridPane panel = new GridPane();
        panel.setHgap(10);
        panel.setVgap(10);
        panel.setPadding(new Insets(15));

        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 12345678-9");

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre completo");

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("Ej: +56912345678");

        panel.add(new Label("RUT:"), 0, 0);
        panel.add(txtRut, 1, 0);
        panel.add(new Label("Nombre:"), 0, 1);
        panel.add(txtNombre, 1, 1);
        panel.add(new Label("Teléfono:"), 0, 2);
        panel.add(txtTelefono, 1, 2);

        ventana.getDialogPane().setContent(panel);

        Optional<ButtonType> respuesta = ventana.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == botonGuardar) {
            try {
                Cliente nuevoCliente = new Cliente(
                        txtRut.getText(),
                        txtNombre.getText(),
                        txtTelefono.getText()
                );
                clienteDAO.guardar(nuevoCliente);
                cargarClientes();
                cbCliente.setValue(nuevoCliente);
                mostrarExito("Cliente " + nuevoCliente.getNombre() + " registrado.");
            } catch (IllegalArgumentException e) {
                mostrarError(e.getMessage());
            } catch (PersistenciaException e) {
                mostrarError("No se pudo guardar el cliente: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onEditar() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Debes seleccionar un envío de la tabla para editar.");
            return;
        }

        if (seleccionado.getEstado().equalsIgnoreCase("Entregado")) {
            mostrarError("No se puede editar un envío en estado Entregado.");
            return;
        }

        envioEnEdicion = seleccionado;

        txtCodigo.setText(seleccionado.getCodigoSeguimiento());
        txtCodigo.setDisable(true);
        cbTipoEnvio.setValue(seleccionado.getTipo());
        cbTipoEnvio.setDisable(true);
        cbCliente.setValue(seleccionado.getCliente());
        txtPeso.setText(String.valueOf(seleccionado.getPesoKg()));
        cbDestino.setValue(seleccionado.getDestino());
        txtFecha.setText(seleccionado.getFechaEnvio());

        if (seleccionado instanceof EnvioEstandar) {
            EnvioEstandar estandar = (EnvioEstandar) seleccionado;
            cbEmbalaje.setValue(estandar.getTipoEmbalaje());
            chkRequiereFirma.setSelected(estandar.isFirmaRecepcion());
        } else if (seleccionado instanceof EnvioExpress) {
            EnvioExpress express = (EnvioExpress) seleccionado;
            cbFranjaHoraria.setValue(express.getFranjaHoraria());
            cbPrioridad.setValue(express.getPrioridad());
            chkGarantia.setSelected(express.isTieneGarantia());
        }

        activarCampos();
        btnGuardar.setText("Guardar cambios");
        mostrarInfo("Editando envío " + seleccionado.getCodigoSeguimiento() + ".");
    }

    @FXML
    private void onAvanzarEstado() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Debes seleccionar un envío para avanzar su estado.");
            return;
        }

        String estadoActual = seleccionado.getEstado();
        String siguienteEstado = "";

        if (estadoActual.equalsIgnoreCase("En Bodega")) {
            siguienteEstado = "En Ruta";
        } else if (estadoActual.equalsIgnoreCase("En Ruta")) {
            siguienteEstado = "Entregado";
        } else {
            mostrarError("Este envío ya está en su estado final (Entregado).");
            return;
        }

        try {
            envioDAO.avanzarEstado(seleccionado.getCodigoSeguimiento(), estadoActual, siguienteEstado);
            limpiarFormulario();
            aplicarFiltros();
            mostrarExito("El envío " + seleccionado.getCodigoSeguimiento() + " pasó a estado: " + siguienteEstado + ".");
        } catch (PersistenciaException e) {
            mostrarError("No se pudo cambiar el estado: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Debes seleccionar un envío de la tabla para eliminar.");
            return;
        }

        if (seleccionado.getEstado().equalsIgnoreCase("Entregado")) {
            mostrarError("No se puede eliminar un envío en estado Entregado.");
            return;
        }

        try {
            envioDAO.eliminar(seleccionado.getCodigoSeguimiento());
            limpiarFormulario();
            aplicarFiltros();
            mostrarExito("Envío " + seleccionado.getCodigoSeguimiento() + " eliminado.");
        } catch (PersistenciaException e) {
            mostrarError("No se pudo eliminar el envío: " + e.getMessage());
        }
    }

    private Envio crearEnvio() {
        String codigo = txtCodigo.getText();
        String tipo = cbTipoEnvio.getValue();
        Cliente cliente = cbCliente.getValue();
        String destino = cbDestino.getValue();
        String fechaEnvio = txtFecha.getText();

        if (tipo == null) {
            throw new IllegalArgumentException("Debes seleccionar un tipo de envío.");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("Debes seleccionar un cliente.");
        }
        if (destino == null) {
            throw new IllegalArgumentException("Debes seleccionar un destino.");
        }

        double peso = convertirAPeso(txtPeso.getText());

        if (tipo.equals("Estándar")) {
            String embalaje = cbEmbalaje.getValue();
            if (embalaje == null) {
                throw new IllegalArgumentException("Debes seleccionar el embalaje.");
            }
            boolean requiereFirma = chkRequiereFirma.isSelected();
            return new EnvioEstandar(codigo, cliente, peso, destino, fechaEnvio, embalaje, requiereFirma);
        } else {
            String franja = cbFranjaHoraria.getValue();
            Integer prioridad = cbPrioridad.getValue();
            if (franja == null) {
                throw new IllegalArgumentException("Debes seleccionar la franja horaria.");
            }
            if (prioridad == null) {
                throw new IllegalArgumentException("Debes seleccionar la prioridad (1 a 3).");
            }
            boolean tieneGarantia = chkGarantia.isSelected();
            return new EnvioExpress(codigo, cliente, peso, destino, fechaEnvio, franja, prioridad, tieneGarantia);
        }
    }

    private double convertirAPeso(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El peso es obligatorio.");
        }
        try {
            String textoLimpio = texto.trim().replace(",", ".");
            return Double.parseDouble(textoLimpio);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El peso debe ser un número válido (ej: 2.5).");
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText();
        if (texto == null) {
            texto = "";
        } else {
            texto = texto.trim();
        }

        String tipo = cbFiltroTipo.getValue();
        if (tipo == null) {
            tipo = "Todos";
        }

        try {
            List<Envio> resultados = envioDAO.buscar(texto, tipo);
            tablaEnvios.setItems(FXCollections.observableArrayList(resultados));
            actualizarBotonesTabla(tablaEnvios.getSelectionModel().getSelectedItem());
        } catch (PersistenciaException e) {
            tablaEnvios.getItems().clear();
            mostrarError("Error al buscar envíos: " + e.getMessage());
        }
    }

    private void cargarClientes() {
        try {
            List<Cliente> listaClientes = clienteDAO.listarTodos();
            cbCliente.setItems(FXCollections.observableArrayList(listaClientes));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void activarCampos() {
        String tipo = cbTipoEnvio.getValue();
        boolean esEstandar = "Estándar".equals(tipo);
        boolean esExpress = "Express".equals(tipo);

        gpEstandar.setDisable(!esEstandar);
        chkRequiereFirma.setDisable(!esEstandar);

        gpExpress.setDisable(!esExpress);
        chkGarantia.setDisable(!esExpress);
    }

    private void actualizarBotonesTabla(Envio seleccionado) {
        if (seleccionado == null) {
            btnAvanzarEstado.setDisable(true);
            btnEditar.setDisable(true);
            btnEliminar.setDisable(true);
            return;
        }

        boolean estaEntregado = seleccionado.getEstado().equalsIgnoreCase("Entregado");
        btnAvanzarEstado.setDisable(estaEntregado);
        btnEditar.setDisable(estaEntregado);
        btnEliminar.setDisable(estaEntregado);
    }

    private void limpiarFormulario() {
        envioEnEdicion = null;

        txtCodigo.setDisable(false);
        txtCodigo.clear();
        cbTipoEnvio.setDisable(false);
        cbTipoEnvio.setValue(null);
        cbCliente.setValue(null);
        txtPeso.clear();
        cbDestino.setValue(null);
        txtFecha.clear();

        cbEmbalaje.setValue(null);
        chkRequiereFirma.setSelected(false);

        cbFranjaHoraria.setValue(null);
        cbPrioridad.setValue(null);
        chkGarantia.setSelected(false);

        btnGuardar.setText("Guardar envío");
        activarCampos();
        tablaEnvios.getSelectionModel().clearSelection();
        actualizarBotonesTabla(null);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8; -fx-background-color: #eef5ec; -fx-border-color: #a9cfa1; -fx-text-fill: #1e4620;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8; -fx-background-color: #eef3f8; -fx-border-color: #a8c1d9; -fx-text-fill: #1f3a56;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8; -fx-background-color: #fbeeee; -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }
}