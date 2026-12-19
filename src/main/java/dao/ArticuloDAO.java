package dao;

import database.ConexionDB;
import model.ArticuloColeccionable;
import model.Demanda;
import model.Rareza;
import model.Tamano;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ArticuloDAO {

    public boolean existeArticulo(String nombre) {
        String sql = "SELECT COUNT(*) FROM stock_chiikawa WHERE LOWER(nombre) = LOWER(?)";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombre);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar existencia: " + e.getMessage());
        }
        return false;
    }

    public boolean guardarArticulo(ArticuloColeccionable articulo) {
        String sql = "INSERT INTO stock_chiikawa (nombre, precio_base, envio_proporcional, rareza_id, tamano_id, demanda_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, articulo.getNombre());
            pstmt.setDouble(2, articulo.getPrecioBase());
            pstmt.setDouble(3, articulo.getEnvioProporcional());
            pstmt.setInt(4, articulo.getRareza().ordinal() + 1);
            pstmt.setInt(5, articulo.getTamano().ordinal() + 1);
            pstmt.setInt(6, articulo.getDemanda().ordinal() + 1);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al guardar artículo: " + e.getMessage());
            return false;
        }
    }

    public List<ArticuloColeccionable> obtenerTodosLosArticulos() {
        List<ArticuloColeccionable> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, precio_base, envio_proporcional, rareza_id, tamano_id, demanda_id FROM stock_chiikawa";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String nombre = rs.getString("nombre");
                double precioBase = rs.getDouble("precio_base");
                double envioProporcional = rs.getDouble("envio_proporcional");

                Rareza rareza = Rareza.values()[rs.getInt("rareza_id") - 1];
                Tamano tamano = Tamano.values()[rs.getInt("tamano_id") - 1];
                Demanda demanda = Demanda.values()[rs.getInt("demanda_id") - 1];

                ArticuloColeccionable articulo = new ArticuloColeccionable(
                        nombre, precioBase, envioProporcional, rareza, tamano, demanda
                );
                articulo.setId(rs.getInt("id"));
                lista.add(articulo);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener artículos: " + e.getMessage());
        }
        return lista;
    }

    public boolean eliminarArticuloPorId(int id) {
        String sql = "DELETE FROM stock_chiikawa WHERE id = ?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar artículo: " + e.getMessage());
            return false;
        }
    }
}
