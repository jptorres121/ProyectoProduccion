package app.database;

import app.models.Compra;
import app.models.Obra;
import app.models.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Reemplaza a BaseDatosSimulada.
 * Lee y escribe en MySQL o SQLite según ConexionDB.getTipo().
 *
 * Uso en los controladores:
 *   BaseDatosReal.getObras()
 *   BaseDatosReal.getUsuarios()
 *   BaseDatosReal.getCompras()
 */
public class BaseDatosReal {

    // ══ OBRAS ════════════════════════════════════════════

    public static List<Obra> getObras() {
        List<Obra> lista = new ArrayList<>();
        String sql = "SELECT id, titulo, autor, precio, stock FROM obras ORDER BY titulo";
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Obra(
                    rs.getInt("id"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getDouble("precio"),
                    rs.getInt("stock")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error cargando obras: " + e.getMessage());
        }
        return lista;
    }

    public static boolean agregarObra(Obra o) {
        String sql = "INSERT INTO obras (titulo, autor, precio, stock) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, o.getTitulo());
            ps.setString(2, o.getAutor());
            ps.setDouble(3, o.getPrecio());
            ps.setInt(4, o.getStock());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error agregando obra: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarObra(Obra o) {
        String sql = "UPDATE obras SET titulo=?, autor=?, precio=?, stock=? WHERE id=?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, o.getTitulo());
            ps.setString(2, o.getAutor());
            ps.setDouble(3, o.getPrecio());
            ps.setInt(4, o.getStock());
            ps.setInt(5, o.getId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error actualizando obra: " + e.getMessage());
            return false;
        }
    }

    public static boolean eliminarObra(int id) {
        try (PreparedStatement ps = ConexionDB.getConexion()
                .prepareStatement("DELETE FROM obras WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error eliminando obra: " + e.getMessage());
            return false;
        }
    }

    // ══ USUARIOS ═════════════════════════════════════════

    public static List<Usuario> getUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, email, habilitado FROM usuarios ORDER BY nombre";
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Usuario(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("email"),
                    rs.getInt("habilitado") == 1
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error cargando usuarios: " + e.getMessage());
        }
        return lista;
    }

    public static boolean actualizarUsuario(Usuario u) {
        String sql = "UPDATE usuarios SET nombre=?, email=?, habilitado=? WHERE id=?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setInt(3, u.isHabilitado() ? 1 : 0);
            ps.setInt(4, u.getId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error actualizando usuario: " + e.getMessage());
            return false;
        }
    }

    public static boolean eliminarUsuario(int id) {
        try (PreparedStatement ps = ConexionDB.getConexion()
                .prepareStatement("DELETE FROM usuarios WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error eliminando usuario: " + e.getMessage());
            return false;
        }
    }

    /** Valida login. Devuelve el Usuario si email+password coinciden, null si no. */
    public static Usuario login(String email, String password) {
        String sql = "SELECT id, nombre, email, habilitado, rol FROM usuarios " +
                     "WHERE email=? AND password=? AND habilitado=1";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Usuario(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("email"),
                    rs.getInt("habilitado") == 1
                );
            }
        } catch (SQLException e) {
            System.err.println("Error en login: " + e.getMessage());
        }
        return null;
    }

    // ══ COMPRAS ══════════════════════════════════════════

    public static List<Compra> getCompras() {
        List<Compra> lista = new ArrayList<>();
        // JOIN para traer nombre de usuario y titulo de obra
        String sql =
            "SELECT c.id, u.nombre AS usuario, o.titulo AS obra, c.total, c.fecha " +
            "FROM compras c " +
            "JOIN usuarios u ON c.usuario_id = u.id " +
            "JOIN obras    o ON c.obra_id    = o.id " +
            "ORDER BY c.fecha DESC";
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Compra(
                    rs.getInt("id"),
                    rs.getString("usuario"),
                    rs.getString("obra"),
                    rs.getDouble("total"),
                    rs.getString("fecha")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error cargando compras: " + e.getMessage());
        }
        return lista;
    }

    public static boolean registrarCompra(int usuarioId, int obraId, double total, String fecha) {
        String sql = "INSERT INTO compras (usuario_id, obra_id, total, fecha) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, obraId);
            ps.setDouble(3, total);
            ps.setString(4, fecha);
            ps.executeUpdate();
            // Reducir stock
            ConexionDB.getConexion()
                .createStatement()
                .execute("UPDATE obras SET stock = stock - 1 WHERE id = " + obraId + " AND stock > 0");
            return true;
        } catch (SQLException e) {
            System.err.println("Error registrando compra: " + e.getMessage());
            return false;
        }
    }
}
