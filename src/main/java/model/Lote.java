package model;

/**
 * Author: Josue Francis Sayritupac Izquierdo
 * Email: a25josuesi@iesantonlosada.gal
 * EmailPersonal: Josue108125@gmail.com
 * Date: 22/07/2026
 */

public class Lote {
    private int idLote;
    private int cantidadArticulos;
    private double costoEnvioTotal;

    /**
     * Constructor
     * @param costoEnvioTotal
     * @param cantidadArticulos
     */
    public Lote(double costoEnvioTotal, int cantidadArticulos) {
        this.costoEnvioTotal = costoEnvioTotal;
        this.cantidadArticulos = cantidadArticulos;
    }

    /**
     * Metodo para calcular el envio proporsional
     * @return
     */
    public double calcularEnvioProporsional(){
        if (cantidadArticulos <= 0) return 0.0;
        return costoEnvioTotal / cantidadArticulos;
    }

}
