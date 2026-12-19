package model;

/**
 * Author: Josue Francis Sayritupac Izquierdo
 * Email: a25josuesi@iesantonlosada.gal
 * EmailPersonal: Josue108125@gmail.com
 * Date: 22/07/2026
 */
/*Enunciado*/

public abstract class Producto {
    protected int id;
    protected double precioBase;
    protected double envioProporcional;
    protected String nombre;

    /**
     * Constructor
     * @param nombre
     * @param precioBase
     * @param envioProporcional
     */
    public Producto(String nombre, double precioBase, double envioProporcional) {
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.envioProporcional = envioProporcional;
    }

    /*Getter Zone*/
    public double getPrecioBase() {
        return precioBase;
    }
    public double getEnvioProporcional() {
        return envioProporcional;
    }

    public abstract double calcularPrecioSugerido();

    public int getId() { return this.id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return this.nombre; }
}
