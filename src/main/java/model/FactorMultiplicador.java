package model;

/**
 * Author: Josue Francis Sayritupac Izquierdo
 * Email: a25josuesi@iesantonlosada.gal
 * EmailPersonal: Josue108125@gmail.com
 * Date: 22/07/2026
 */

public class FactorMultiplicador {
    private int id;
    private String categoria;
    private String nombre;
    private double valor;

    /**
     * Constructor
     * @param categoria
     * @param nombre
     * @param valor
     */
    public FactorMultiplicador(String categoria, String nombre, double valor) {
        this.categoria = categoria;
        this.nombre = nombre;
        this.valor = valor;
    }

    /*Getter Zone*/
    public int getId() {
        return id;
    }
    public String getCategoria() {
        return categoria;
    }
    public String getNombre() {
        return nombre;
    }
    public double getValor() {
        return valor;
    }

}
