package model;

public enum Tamano {
    LLAVERO(1.0),
    PEQUENO(1.10),
    MEDIANO(1.20),
    GRANDE(1.80);

    private final double multiplicador;

    private Tamano(double multiplicador){
        this.multiplicador = multiplicador;
    }

    public double getMultiplicador(){
        return multiplicador;
    }
}
