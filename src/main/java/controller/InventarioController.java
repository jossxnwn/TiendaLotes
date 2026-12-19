package controller;

import dao.ArticuloDAO;
import model.ArticuloColeccionable;
import model.Demanda;
import model.Rareza;
import model.Tamano;

import java.util.List;

public class InventarioController {

    private final ArticuloDAO articuloDAO;

    public InventarioController() {
        this.articuloDAO = new ArticuloDAO();
    }

    public boolean registrarArticulo(String nombre, double precioBase, double envioProporcional,
                                     Rareza rareza, Tamano tamano, Demanda demanda) {
        if (articuloDAO.existeArticulo(nombre)) {
            return false;
        }
        ArticuloColeccionable nuevoArticulo = new ArticuloColeccionable(
                nombre, precioBase, envioProporcional, rareza, tamano, demanda
        );
        return articuloDAO.guardarArticulo(nuevoArticulo);
    }

    public List<ArticuloColeccionable> getInventario() {
        return articuloDAO.obtenerTodosLosArticulos();
    }

    public boolean eliminarArticulo(int id) {
        return articuloDAO.eliminarArticuloPorId(id);
    }
}
