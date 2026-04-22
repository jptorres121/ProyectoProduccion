package app.controllers;

import app.database.BaseDatosSimulada;
import app.models.Obra;
import app.models.Usuario;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class UsuarioController {

    // ── Sidebar ─────────────────────────────────────────
    @FXML private Label lblNombreSidebar;
    @FXML private Label lblCorreoSidebar;
    @FXML private javafx.scene.control.Button btnMain;
    @FXML private javafx.scene.control.Button btnCompras;
    @FXML private javafx.scene.control.Button btnSettings;

    // ── Vistas ──────────────────────────────────────────
    @FXML private VBox vistaMain;
    @FXML private VBox vistaCompras;
    @FXML private VBox vistaSettings;

    // ── Vista Main ──────────────────────────────────────
    @FXML private TableView<Obra>        tablaLibros;
    @FXML private TableColumn<Obra,Integer> colId;
    @FXML private TableColumn<Obra,String>  colTitulo;
    @FXML private TableColumn<Obra,String>  colAutor;
    @FXML private TableColumn<Obra,Double>  colPrecio;
    @FXML private TableColumn<Obra,Integer> colStock;
    @FXML private Label lblSeleccionado;
    @FXML private Label lblPrecioSeleccionado;

    // ── Vista Compras ───────────────────────────────────
    @FXML private TableView<Obra>           tablaCarrito;
    @FXML private TableColumn<Obra,String>  colCarritoTitulo;
    @FXML private TableColumn<Obra,Double>  colCarritoPrecio;
    @FXML private Label lblTotal;

    // ── Vista Settings ──────────────────────────────────
    @FXML private TextField tfNombre;
    @FXML private TextField tfApellido;
    @FXML private TextField tfCorreo;

    // ── Estado ──────────────────────────────────────────
    private ObservableList<Obra> disponibles;
    private ObservableList<Obra> carrito = FXCollections.observableArrayList();
    private Usuario usuarioActual;

    // ────────────────────────────────────────────────────
    @FXML
    public void initialize() {
        // Tabla principal
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        disponibles = FXCollections.observableArrayList(BaseDatosSimulada.getObras());
        tablaLibros.setItems(disponibles);

        // Actualizar label al seleccionar fila
        tablaLibros.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                lblSeleccionado.setText(sel.getTitulo());
                lblPrecioSeleccionado.setText("$ " + (int) sel.getPrecio());
            } else {
                lblSeleccionado.setText("Selecciona una obra");
                lblPrecioSeleccionado.setText("");
            }
        });

        // Tabla carrito
        colCarritoTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colCarritoPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        tablaCarrito.setItems(carrito);

        // Cargar primer usuario como ejemplo
        if (!BaseDatosSimulada.getUsuarios().isEmpty()) {
            setUsuario(BaseDatosSimulada.getUsuarios().get(0));
        }
    }

    /** Recibe el usuario logueado (llamar desde LoginController) */
    public void setUsuario(Usuario u) {
        this.usuarioActual = u;
        lblNombreSidebar.setText(u.getNombre());
        lblCorreoSidebar.setText(u.getEmail());
        tfNombre.setText(u.getNombre());
        tfCorreo.setText(u.getEmail());
    }

    // ── Navegación ──────────────────────────────────────

    @FXML private void mostrarMain() {
        mostrar(vistaMain);
        resaltarBtn(btnMain);
    }

    @FXML private void mostrarCompras() {
        actualizarTotal();
        mostrar(vistaCompras);
        resaltarBtn(btnCompras);
    }

    @FXML private void mostrarSettings() {
        mostrar(vistaSettings);
        resaltarBtn(btnSettings);
    }

    private void mostrar(VBox vista) {
        vistaMain.setVisible(false);     vistaMain.setManaged(false);
        vistaCompras.setVisible(false);  vistaCompras.setManaged(false);
        vistaSettings.setVisible(false); vistaSettings.setManaged(false);
        vista.setVisible(true);          vista.setManaged(true);
    }

    private void resaltarBtn(javafx.scene.control.Button activo) {
        String inactivo = "-fx-background-color: #3a3a5a; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 8 12; -fx-cursor: hand; -fx-background-radius: 6;";
        String activoStyle = "-fx-background-color: #5a5aaa; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 8 12; -fx-cursor: hand; -fx-background-radius: 6;";
        btnMain.setStyle(inactivo);
        btnCompras.setStyle(inactivo);
        btnSettings.setStyle(inactivo);
        activo.setStyle(activoStyle);
    }

    // ── Acciones Main ────────────────────────────────────

    @FXML
    private void agregarObra() {
        Obra o = tablaLibros.getSelectionModel().getSelectedItem();
        if (o != null && !carrito.contains(o)) {
            carrito.add(o);
            actualizarTotal();
            mostrarAlerta("Agregado", "\"" + o.getTitulo() + "\" añadido al carrito.");
        }
    }

    // ── Acciones Compras ─────────────────────────────────

    @FXML
    private void pagar() {
        if (carrito.isEmpty()) {
            mostrarAlerta("Carrito vacío", "Agrega libros antes de pagar.");
            return;
        }
        mostrarAlerta("Pago exitoso", "Compra realizada. Total: " + lblTotal.getText());
        carrito.clear();
        actualizarTotal();
        mostrarMain();
    }

    private void actualizarTotal() {
        double total = carrito.stream().mapToDouble(Obra::getPrecio).sum();
        lblTotal.setText("$ " + (int) total);
    }

    // ── Acciones Settings ────────────────────────────────

    @FXML
    private void subirFoto() {
        mostrarAlerta("Foto", "Función para subir foto (pendiente de implementar).");
    }

    @FXML
    private void guardarDatos() {
        if (usuarioActual != null) {
            String nombre = tfNombre.getText().trim();
            String correo = tfCorreo.getText().trim();
            if (!nombre.isEmpty()) usuarioActual.setNombre(nombre);
            if (!correo.isEmpty()) usuarioActual.setEmail(correo);
            lblNombreSidebar.setText(usuarioActual.getNombre());
            lblCorreoSidebar.setText(usuarioActual.getEmail());
            mostrarAlerta("Guardado", "Datos actualizados correctamente.");
        }
    }

    // ── Cerrar sesión ────────────────────────────────────

    @FXML
    private void cerrarSesion(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/app/view/login.fxml"));
            stage.setScene(new Scene(loader.load()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Utilidad ─────────────────────────────────────────

    private void mostrarAlerta(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
