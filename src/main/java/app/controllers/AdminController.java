package app.controllers;

import app.database.BaseDatosSimulada;
import app.models.Compra;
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
import javafx.scene.layout.*;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

public class AdminController {

    // ── NAV ──────────────────────────────────────────────
    @FXML private Button btnNavUsuarios;
    @FXML private Button btnNavObras;
    @FXML private Button btnNavCompras;
    @FXML private Button btnNavBD;

    // ── PANELES ──────────────────────────────────────────
    @FXML private HBox panelUsuarios;
    @FXML private HBox panelObras;
    @FXML private HBox panelCompras;
    @FXML private VBox panelBD;

    // ── USUARIOS ─────────────────────────────────────────
    @FXML private ListView<Usuario> listaUsuariosView;
    @FXML private Label lblUsuNombre;
    @FXML private Label lblUsuEmail;
    @FXML private Label lblUsuEstado;
    @FXML private Label lblUsuLibros;

    // ── OBRAS ─────────────────────────────────────────────
    @FXML private VBox  listaObrasCards;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;

    // ── COMPRAS ───────────────────────────────────────────
    @FXML private TableView<Compra>           tablaCompras;
    @FXML private TableColumn<Compra,Integer> colCompId;
    @FXML private TableColumn<Compra,String>  colCompUsuario;
    @FXML private TableColumn<Compra,String>  colCompObra;
    @FXML private TableColumn<Compra,Double>  colCompTotal;
    @FXML private TableColumn<Compra,String>  colCompFecha;
    @FXML private ListView<String>            listaTopObras;
    @FXML private Label lblMayorVendido;
    @FXML private Label lblMayorStock;

    // ── BASE DE DATOS ─────────────────────────────────────
    @FXML private Button btnMySQL;
    @FXML private Button btnSQLite;
    @FXML private Label  lblBDNombre;
    @FXML private Label  lblBDNombreDer;
    @FXML private Label  lblBDPortadaIzq;
    @FXML private Label  lblBDTituloIzq;
    @FXML private Label  lblBDPortadaDer;
    @FXML private Label  lblBDTituloDer;
    @FXML private Label  lblMySQLMentor;
    @FXML private Label  lblMySQLStock;
    @FXML private Label  lblMySQLValor;
    @FXML private Label  lblSQLiteNombre;
    @FXML private Label  lblSQLiteAutor;
    @FXML private ListView<String> listaBDObras;
    private String bdActual = "MySQL";

    // ── DATOS ─────────────────────────────────────────────
    private ObservableList<Usuario> listaUsuarios;
    private ObservableList<Compra>  listaCompras;

    // ─────────────────────────────────────────────────────
    @FXML
    public void initialize() {
        initUsuarios();
        initObras();
        initCompras();
        initBaseDatos();
    }

    // ══ NAVEGACIÓN ═══════════════════════════════════════
    private void mostrarPanel(Region panel, Button btnActivo) {
        for (Region p : new Region[]{panelUsuarios, panelObras, panelCompras, panelBD}) {
            p.setVisible(false);
            p.setManaged(false);
        }
        panel.setVisible(true);
        panel.setManaged(true);

        String inactivo = "-fx-background-color:#1e1e38; -fx-text-fill:#aaa; "
                        + "-fx-cursor:hand; -fx-border-radius:6; -fx-background-radius:6; -fx-padding:9;";
        String activo   = "-fx-background-color:#c9a84c; -fx-text-fill:#111; "
                        + "-fx-font-weight:bold; -fx-cursor:hand; -fx-border-radius:6; "
                        + "-fx-background-radius:6; -fx-padding:9;";
        for (Button b : new Button[]{btnNavUsuarios, btnNavObras, btnNavCompras, btnNavBD})
            b.setStyle(inactivo);
        btnActivo.setStyle(activo);
    }

    @FXML private void mostrarUsuarios()  { mostrarPanel(panelUsuarios, btnNavUsuarios); }
    @FXML private void mostrarObras()     { mostrarPanel(panelObras,    btnNavObras);    }
    @FXML private void mostrarCompras()   { mostrarPanel(panelCompras,  btnNavCompras);  }
    @FXML private void mostrarBaseDatos() { mostrarPanel(panelBD,       btnNavBD);       }

    // ══ USUARIOS ══════════════════════════════════════════
    private void initUsuarios() {
        listaUsuarios = FXCollections.observableArrayList(BaseDatosSimulada.getUsuarios());
        listaUsuariosView.setItems(listaUsuarios);

        listaUsuariosView.setCellFactory(lv -> new ListCell<Usuario>() {
            @Override
            protected void updateItem(Usuario u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) { setText(null); setStyle(""); }
                else {
                    String estado = u.isHabilitado() ? "🟢" : "🔴";
                    setText(estado + "  " + u.getNombre());
                    setStyle("-fx-font-size:13; -fx-text-fill:white; -fx-background-color:transparent;");
                }
            }
        });

        listaUsuariosView.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, u) -> { if (u != null) mostrarDetalleUsuario(u); });

        if (!listaUsuarios.isEmpty())
            listaUsuariosView.getSelectionModel().selectFirst();
    }

    private void mostrarDetalleUsuario(Usuario u) {
        lblUsuNombre.setText(u.getNombre());
        lblUsuEmail.setText("✉  " + u.getEmail());
        lblUsuEstado.setText(u.isHabilitado() ? "● Habilitado" : "● Inhabilitado");
        lblUsuEstado.setStyle(u.isHabilitado()
            ? "-fx-text-fill:#4caf82; -fx-font-size:11; -fx-font-weight:bold;"
            : "-fx-text-fill:#e05555; -fx-font-size:11; -fx-font-weight:bold;");
        String libros = BaseDatosSimulada.getCompras().stream()
            .filter(c -> c.getUsuario().equals(u.getNombre()))
            .map(Compra::getObra).distinct()
            .collect(Collectors.joining("\n· ", "· ", ""));
        lblUsuLibros.setText(libros.equals("· ") ? "Sin compras registradas" : libros);
    }

    @FXML
    private void borrarUsuario() {
        Usuario u = listaUsuariosView.getSelectionModel().getSelectedItem();
        if (u != null) {
            listaUsuarios.remove(u);
            BaseDatosSimulada.usuarios.remove(u);
            lblUsuNombre.setText("–"); lblUsuEmail.setText("–");
            lblUsuEstado.setText("–"); lblUsuLibros.setText("–");
        } else { alerta("Selecciona un usuario."); }
    }

    @FXML
    private void inhabilitarUsuario() {
        Usuario u = listaUsuariosView.getSelectionModel().getSelectedItem();
        if (u != null) {
            u.setHabilitado(!u.isHabilitado());
            listaUsuariosView.refresh();
            mostrarDetalleUsuario(u);
        } else { alerta("Selecciona un usuario."); }
    }

    // ══ OBRAS ═════════════════════════════════════════════
    private void initObras() { reconstruirCardsObras(); }

    private void reconstruirCardsObras() {
        listaObrasCards.getChildren().clear();
        for (Obra o : BaseDatosSimulada.getObras())
            listaObrasCards.getChildren().add(crearCardObra(o));
    }

    private HBox crearCardObra(Obra o) {
        HBox card = new HBox(16);
        card.setStyle("-fx-background-color:#1a1a2e; -fx-padding:16 20; "
                    + "-fx-border-color:#2a2a4a; -fx-border-radius:10; -fx-background-radius:10;");

        Label icono = new Label("📖");
        icono.setStyle("-fx-font-size:30; -fx-background-color:#1e1e38; "
                     + "-fx-border-color:#2a2a4a; -fx-border-radius:8; -fx-background-radius:8; -fx-padding:8 10;");

        VBox info = new VBox(4);
        Label titulo = new Label(o.getTitulo());
        titulo.setStyle("-fx-font-size:14; -fx-font-weight:bold; -fx-text-fill:white;");
        Label autor = new Label(o.getAutor());
        autor.setStyle("-fx-font-size:11; -fx-text-fill:#888;");
        info.getChildren().addAll(titulo, autor);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox meta = new VBox(6);
        meta.setStyle("-fx-alignment:CENTER_RIGHT;");
        Label precio = new Label("$ " + String.format("%,.0f", o.getPrecio()));
        precio.setStyle("-fx-font-size:14; -fx-font-weight:bold; -fx-text-fill:#c9a84c;");

        String ss = o.getStock() <= 6
            ? "-fx-background-color:#2a0a0a; -fx-text-fill:#e05555; -fx-border-color:#8b0000;"
            : "-fx-background-color:#0a2a1a; -fx-text-fill:#4caf82; -fx-border-color:#1a5a2a;";
        Label stock = new Label("Stock: " + o.getStock());
        stock.setStyle(ss + " -fx-border-radius:20; -fx-background-radius:20; -fx-padding:2 10; -fx-font-size:11; -fx-font-weight:bold;");

        HBox botones = new HBox(8);
        Button btnB = new Button("🗑 Borrar");
        btnB.setStyle("-fx-background-color:#8b0000; -fx-text-fill:white; -fx-cursor:hand; -fx-font-size:11; -fx-padding:5 12;");
        btnB.setOnAction(e -> { BaseDatosSimulada.obras.remove(o); reconstruirCardsObras(); });
        Button btnI = new Button("🔒 Inhabilitar");
        btnI.setStyle("-fx-background-color:#2a3550; -fx-text-fill:white; -fx-cursor:hand; -fx-font-size:11; -fx-padding:5 12;");
        botones.getChildren().addAll(btnB, btnI);

        meta.getChildren().addAll(precio, stock, botones);
        card.getChildren().addAll(icono, info, spacer, meta);
        return card;
    }

    @FXML
    private void agregarObra() {
        try {
            String titulo = txtTitulo.getText().trim();
            String autor  = txtAutor.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int    stock  = Integer.parseInt(txtStock.getText().trim());
            if (titulo.isEmpty() || autor.isEmpty()) { alerta("Título y autor obligatorios."); return; }
            int id = BaseDatosSimulada.obras.stream().mapToInt(Obra::getId).max().orElse(0) + 1;
            BaseDatosSimulada.obras.add(new Obra(id, titulo, autor, precio, stock));
            reconstruirCardsObras();
            limpiarCamposObra();
        } catch (NumberFormatException e) { alerta("Precio y stock deben ser números."); }
    }

    @FXML private void actualizarObra() { alerta("Selecciona una obra de la lista y modifica los campos."); }
    private void limpiarCamposObra() { txtTitulo.clear(); txtAutor.clear(); txtPrecio.clear(); txtStock.clear(); }

    // ══ COMPRAS ═══════════════════════════════════════════
    private void initCompras() {
        colCompId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCompUsuario.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        colCompObra.setCellValueFactory(new PropertyValueFactory<>("obra"));
        colCompTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colCompFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        listaCompras = FXCollections.observableArrayList(BaseDatosSimulada.getCompras());
        tablaCompras.setItems(listaCompras);
        calcularEstadisticas();
    }

    private void calcularEstadisticas() {
        Map<String,Long> conteo = BaseDatosSimulada.getCompras().stream()
            .collect(Collectors.groupingBy(Compra::getObra, Collectors.counting()));
        conteo.entrySet().stream().max(Map.Entry.comparingByValue())
            .ifPresent(e -> lblMayorVendido.setText("📈 Mayor vendido:\n" + e.getKey() + " (" + e.getValue() + " ventas)"));
        BaseDatosSimulada.getObras().stream().max(Comparator.comparingInt(Obra::getStock))
            .ifPresent(o -> lblMayorStock.setText("📦 Mayor stock:\n" + o.getTitulo() + " (" + o.getStock() + " uds)"));
        ObservableList<String> top = FXCollections.observableArrayList();
        conteo.entrySet().stream()
            .sorted(Map.Entry.<String,Long>comparingByValue().reversed())
            .forEach(e -> top.add(e.getKey() + "  —  " + e.getValue() + " ventas"));
        listaTopObras.setItems(top);
    }

    @FXML
    private void filtrarMayorVendido() {
        listaCompras.sort((a, b) -> Long.compare(
            BaseDatosSimulada.getCompras().stream().filter(c -> c.getObra().equals(b.getObra())).count(),
            BaseDatosSimulada.getCompras().stream().filter(c -> c.getObra().equals(a.getObra())).count()));
    }

    @FXML
    private void filtrarMayorStock() {
        listaCompras.sort((a, b) -> {
            int sa = BaseDatosSimulada.obras.stream().filter(o -> o.getTitulo().equals(a.getObra())).mapToInt(Obra::getStock).findFirst().orElse(0);
            int sb = BaseDatosSimulada.obras.stream().filter(o -> o.getTitulo().equals(b.getObra())).mapToInt(Obra::getStock).findFirst().orElse(0);
            return Integer.compare(sb, sa);
        });
    }

    // ══ BASE DE DATOS ═════════════════════════════════════
    private void initBaseDatos() {
        // Cargar lista de obras en el panel BD
        ObservableList<String> obras = FXCollections.observableArrayList();
        BaseDatosSimulada.getObras().forEach(o ->
            obras.add("📖  " + o.getTitulo() + "  ·  " + o.getAutor()));
        listaBDObras.setItems(obras);

        // Al seleccionar una obra, mostrar detalle en ambos lados
        listaBDObras.getSelectionModel().selectedIndexProperty().addListener((obs, oldIdx, newIdx) -> {
            int idx = newIdx.intValue();
            if (idx >= 0 && idx < BaseDatosSimulada.getObras().size()) {
                Obra o = BaseDatosSimulada.getObras().get(idx);
                actualizarDetalleBD(o);
            }
        });

        // Seleccionar primera obra
        if (!BaseDatosSimulada.getObras().isEmpty()) {
            listaBDObras.getSelectionModel().selectFirst();
            actualizarDetalleBD(BaseDatosSimulada.getObras().get(0));
        }
    }

    private void actualizarDetalleBD(Obra o) {
        // Izquierda (MySQL)
        lblBDPortadaIzq.setText("📖");
        lblBDTituloIzq.setText(o.getTitulo());
        lblMySQLMentor.setText(o.getAutor());
        lblMySQLStock.setText(String.valueOf(o.getStock()));
        lblMySQLValor.setText("$ " + String.format("%,.0f", o.getPrecio()));

        // Derecha (SQLite)
        lblBDPortadaDer.setText("📗");
        lblBDTituloDer.setText(o.getTitulo());
        lblSQLiteNombre.setText(o.getTitulo());
        lblSQLiteAutor.setText(o.getAutor());
    }

    @FXML
    private void seleccionarMySQL() {
        bdActual = "MySQL";
        lblBDNombre.setText("MySQL");
        String act = "-fx-background-color:#c9a84c; -fx-text-fill:#111; -fx-font-weight:bold; "
                   + "-fx-cursor:hand; -fx-padding:8 20; -fx-border-radius:8; -fx-background-radius:8;";
        String ina = "-fx-background-color:#1e1e38; -fx-text-fill:#aaa; "
                   + "-fx-cursor:hand; -fx-padding:8 20; -fx-border-radius:8; -fx-background-radius:8;";
        btnMySQL.setStyle(act);
        btnSQLite.setStyle(ina);
    }

    @FXML
    private void seleccionarSQLite() {
        bdActual = "SQLite";
        lblBDNombre.setText("SQLite");
        String act = "-fx-background-color:#7b8cde; -fx-text-fill:white; -fx-font-weight:bold; "
                   + "-fx-cursor:hand; -fx-padding:8 20; -fx-border-radius:8; -fx-background-radius:8;";
        String ina = "-fx-background-color:#1e1e38; -fx-text-fill:#aaa; "
                   + "-fx-cursor:hand; -fx-padding:8 20; -fx-border-radius:8; -fx-background-radius:8;";
        btnSQLite.setStyle(act);
        btnMySQL.setStyle(ina);
    }

    // ══ CERRAR SESIÓN ═════════════════════════════════════
    @FXML
    private void cerrarSesion(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(new FXMLLoader(getClass().getResource("/app/view/login.fxml")).load()));
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ══ UTILIDADES ════════════════════════════════════════
    private void alerta(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Aviso"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
