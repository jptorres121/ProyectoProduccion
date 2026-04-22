package app.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestiona la conexión a MySQL o SQLite.
 * Cambiar el tipo con: ConexionDB.setTipo(TipoBD.MYSQL)
 *                  o:  ConexionDB.setTipo(TipoBD.SQLITE)
 */
public class ConexionDB {

    public enum TipoBD { MYSQL, SQLITE }

    // ── Configuración MySQL ─────────────────────────────
    // Cambia estos valores según tu instalación local
    private static final String MYSQL_URL  = "jdbc:mysql://localhost:3306/mendoza_biblioteca"
                                           + "?useSSL=false&serverTimezone=America/Bogota"
                                           + "&allowPublicKeyRetrieval=true";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASS = "admin";   // <- cambia tu contraseña

    // ── Configuración SQLite ────────────────────────────
    // El archivo .db se crea automáticamente en la carpeta del proyecto
    private static final String SQLITE_URL = "jdbc:sqlite:mendoza_biblioteca.db";

    // ── Estado actual ───────────────────────────────────
    private static TipoBD tipoBD = TipoBD.SQLITE;   // SQLite por defecto
    private static Connection conexion = null;

    // ────────────────────────────────────────────────────

    /** Cambia el motor de base de datos y cierra la conexión anterior */
    public static void setTipo(TipoBD tipo) {
        if (tipoBD != tipo) {
            cerrar();
            tipoBD = tipo;
        }
    }

    public static TipoBD getTipo() { return tipoBD; }

    /**
     * Devuelve la conexión activa (la abre si está cerrada).
     * Si falla, lanza RuntimeException con el mensaje de error.
     */
    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conexion = crearConexion();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar conexion: " + e.getMessage(), e);
        }
        return conexion;
    }

    private static Connection crearConexion() {
        try {
            if (tipoBD == TipoBD.MYSQL) {
                // Cargar driver MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection c = DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASS);
                System.out.println("[DB] Conectado a MySQL - mendoza_biblioteca");
                return c;
            } else {
                // Cargar driver SQLite
                Class.forName("org.sqlite.JDBC");
                Connection c = DriverManager.getConnection(SQLITE_URL);
                // Habilitar foreign keys en SQLite
                c.createStatement().execute("PRAGMA foreign_keys = ON");
                System.out.println("[DB] Conectado a SQLite - mendoza_biblioteca.db");
                return c;
            }
        } catch (ClassNotFoundException e) {
            String driver = (tipoBD == TipoBD.MYSQL) ? "MySQL Connector/J" : "SQLite JDBC";
            throw new RuntimeException(
                "Driver no encontrado: " + driver + "\n" +
                "Verifica las dependencias en pom.xml.\n" + e.getMessage(), e);
        } catch (SQLException e) {
            throw new RuntimeException(
                "No se pudo conectar a " + tipoBD + ":\n" + e.getMessage() +
                (tipoBD == TipoBD.MYSQL ? "\n→ Verifica que MySQL esté corriendo y las credenciales en ConexionDB.java" : ""), e);
        }
    }

    /** Inicializa la base de datos SQLite con las tablas y datos si no existen */
    public static void inicializarSQLite() {
        setTipo(TipoBD.SQLITE);
        Connection c = getConexion();
        try {
            // Verificar si ya tiene datos
            var rs = c.createStatement().executeQuery(
                "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='usuarios'");
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("[SQLite] Base de datos ya existe, omitiendo inicializacion.");
                return;
            }
        } catch (SQLException ignored) {}

        // Crear tablas y datos desde el script embebido
        String[] sentencias = SQLITE_INIT_SQL.split(";");
        try {
            c.setAutoCommit(false);
            for (String sql : sentencias) {
                String s = sql.trim();
                if (!s.isEmpty() && !s.startsWith("--") && !s.startsWith("PRAGMA")) {
                    c.createStatement().execute(s);
                }
            }
            c.commit();
            c.setAutoCommit(true);
            System.out.println("[SQLite] Base de datos inicializada con datos de ejemplo.");
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ex) { /* ignorar */ }
            throw new RuntimeException("Error inicializando SQLite: " + e.getMessage(), e);
        }
    }

    /** Cierra la conexión activa */
    public static void cerrar() {
        if (conexion != null) {
            try { conexion.close(); } catch (SQLException ignored) {}
            conexion = null;
        }
    }

    // ── SQL embebido para auto-inicializar SQLite ───────
    // (mismos datos que mendoza_sqlite.sql, sin acentos para evitar encoding)
    private static final String SQLITE_INIT_SQL =
        "PRAGMA foreign_keys = ON;" +
        "CREATE TABLE IF NOT EXISTS usuarios (" +
        "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
        "  nombre TEXT NOT NULL, apellido TEXT NOT NULL," +
        "  email TEXT NOT NULL UNIQUE, password TEXT NOT NULL DEFAULT '1234'," +
        "  habilitado INTEGER NOT NULL DEFAULT 1," +
        "  rol TEXT NOT NULL DEFAULT 'usuario'," +
        "  created_at TEXT DEFAULT (datetime('now')));" +
        "CREATE TABLE IF NOT EXISTS obras (" +
        "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
        "  titulo TEXT NOT NULL, autor TEXT NOT NULL," +
        "  precio REAL NOT NULL, stock INTEGER NOT NULL DEFAULT 0," +
        "  genero TEXT," +
        "  created_at TEXT DEFAULT (datetime('now')));" +
        "CREATE TABLE IF NOT EXISTS compras (" +
        "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
        "  usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE," +
        "  obra_id    INTEGER NOT NULL REFERENCES obras(id)    ON DELETE CASCADE," +
        "  total REAL NOT NULL, fecha TEXT NOT NULL);" +
        // usuarios
        "INSERT INTO usuarios (nombre,apellido,email,password,habilitado,rol) VALUES" +
        "('Carlos','Ramirez','carlos@email.com','1234',1,'usuario')," +
        "('Ana Lucia','Torres','ana@email.com','1234',1,'usuario')," +
        "('Miguel','Pena','miguel@email.com','1234',1,'usuario')," +
        "('Laura','Gomez','laura@email.com','1234',1,'usuario')," +
        "('Andres','Morales','andres@email.com','1234',1,'usuario')," +
        "('Sofia','Herrera','sofia@email.com','1234',0,'usuario')," +
        "('Juan','Cardenas','juan@email.com','1234',1,'usuario')," +
        "('Valentina','Rios','valentina@email.com','1234',1,'usuario')," +
        "('Admin','Sistema','admin@mendoza.com','admin123',1,'admin');" +
        // obras
        "INSERT INTO obras (titulo,autor,precio,stock,genero) VALUES" +
        "('Satanas','Mario Mendoza',45000,12,'Novela negra')," +
        "('Akasha','Mario Mendoza',38000,9,'Terror')," +
        "('Scorpio City','Mario Mendoza',42000,7,'Thriller')," +
        "('La melancolia de los feos','Mario Mendoza',39000,8,'Drama')," +
        "('Relato de un asesino','Mario Mendoza',41000,6,'Novela negra')," +
        "('El libro negro de la noche','Mario Mendoza',43000,10,'Horror')," +
        "('Cobro de sangre','Mario Mendoza',37000,5,'Thriller')," +
        "('La lectora de bacon','Mario Mendoza',36000,11,'Drama')," +
        "('Cien anios de soledad','Gabriel Garcia Marquez',55000,15,'Realismo magico')," +
        "('El amor en tiempos del colera','Gabriel Garcia Marquez',48000,13,'Romance')," +
        "('La hojarasca','Gabriel Garcia Marquez',35000,4,'Ficcion')," +
        "('El coronel no tiene quien le escriba','Gabriel Garcia Marquez',32000,6,'Ficcion')," +
        "('La voragine','Jose Eustasio Rivera',29000,3,'Aventura')," +
        "('Maria','Jorge Isaacs',27000,7,'Romance')," +
        "('Sin remedio','Antonio Caballero',44000,8,'Novela')," +
        "('Los ejercitos','Evelio Rosero',33000,6,'Drama');" +
        // compras
        "INSERT INTO compras (usuario_id,obra_id,total,fecha) VALUES" +
        "(1,1,45000,'2026-01-05'),(1,3,42000,'2026-01-18')," +
        "(2,2,38000,'2026-02-03'),(2,5,41000,'2026-02-14'),(2,9,55000,'2026-03-01')," +
        "(3,3,42000,'2026-02-20'),(3,6,43000,'2026-03-05')," +
        "(4,9,55000,'2026-01-10'),(4,10,48000,'2026-02-28')," +
        "(5,1,45000,'2026-03-12'),(5,4,39000,'2026-03-15')," +
        "(7,2,38000,'2026-03-20'),(7,8,36000,'2026-04-01')," +
        "(8,11,35000,'2026-04-05'),(8,13,29000,'2026-04-10')";
}
