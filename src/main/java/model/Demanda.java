package model;

public enum Demanda {
    KillerLotes(0.8),
    NORMAL(1.0),
    SOLICITADO(1.10),
    SUPERSOLICITADO(1.30);

    private final double multiplicador;

    private Demanda(double multiplicador){
        this.multiplicador = multiplicador;
    }

    public double getMultiplicador(){
        return multiplicador;
    }
}
