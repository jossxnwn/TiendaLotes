package dao;

import database.ConexionDB;

import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class VentaDAO {

    public boolean registrarVentaCompleta(double totalVenta, DefaultTableModel modeloTabla) {
        Connection conn = null;

        try {
            conn = ConexionDB.getConexion();
            conn.setAutoCommit(false);

            String sqlVenta = "INSERT INTO ventas (total, fecha) VALUES (?, NOW())";
            int idVentaGenerada = 0;

            try (PreparedStatement pstmtVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                pstmtVenta.setDouble(1, totalVenta);
                pstmtVenta.executeUpdate();

                try (ResultSet rs = pstmtVenta.getGeneratedKeys()) {
                    if (rs.next()) {
                        idVentaGenerada = rs.getInt(1);
                    }
                }
            }

            String sqlDetalle = "INSERT INTO detalles_venta (id_venta, nombre_articulo, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";

            try (PreparedStatement pstmtDetalle = conn.prepareStatement(sqlDetalle)) {
                for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                    int cantidad = Integer.parseInt(modeloTabla.getValueAt(i, 0).toString().trim());
                    String nombre = modeloTabla.getValueAt(i, 1).toString();
                    double precio = Double.parseDouble(
                            modeloTabla.getValueAt(i, 2).toString().replace("S/", "").replace(",", ".").trim()
                    );

                    pstmtDetalle.setInt(1, idVentaGenerada);
                    pstmtDetalle.setString(2, nombre);
                    pstmtDetalle.setInt(3, cantidad);
                    pstmtDetalle.setDouble(4, precio);
                    pstmtDetalle.addBatch();
                }
                pstmtDetalle.executeBatch();
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (Exception ex) {
                System.out.println("Error crítico en rollback: " + ex.getMessage());
            }
            System.out.println("Error al registrar venta: " + e.getMessage());
            return false;

        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception ignored) {
            }
        }
    }
}
