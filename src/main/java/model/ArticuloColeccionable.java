package model;

/**
 * Author: Josue Francis Sayritupac Izquierdo
 * Email: a25josuesi@iesantonlosada.gal
 * EmailPersonal: Josue108125@gmail.com
 * Date: 22/07/2026
 */
/*Enunciado*/

public class ArticuloColeccionable extends Producto{
    private Rareza rareza;
    private Tamano tamano;
    private Demanda demanda;

    /**
     * Constructor
     * @param nombre
     * @param precioBase
     * @param envioProporcional
     * @param rareza
     * @param tamano
     * @param demanda
     */
    public ArticuloColeccionable(String nombre, double precioBase, double envioProporcional, Rareza rareza,
                                 Tamano tamano, Demanda demanda){
        super(nombre, precioBase, envioProporcional);
        this.rareza = rareza;
        this.tamano = tamano;
        this.demanda = demanda;
    }

    /**
     * Calcular el precio de un articulo coleccionable
     * @return
     */
    @Override
    public double calcularPrecioSugerido(){
        double precioConFactores = this.precioBase * rareza.getMultiplicador() * tamano.getMultiplicador() * demanda.getMultiplicador();
        return precioConFactores + this.envioProporcional;
    }

    public Rareza getRareza() {
        return rareza;
    }

    public Tamano getTamano() {
        return tamano;
    }

    public Demanda getDemanda() {
        return demanda;
    }
}
