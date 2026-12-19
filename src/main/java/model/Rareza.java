package model;
public enum Rareza {
    BASICO(1.05),
    NORMAL(1.10),
    RARO(1.20),
    SUPER_RARO(1.40),
    UNICO(1.80);

    // Atributo privado que guardará el número del multiplicador
    private final double multiplicador;

    // Constructor del Enum (siempre es privado en los enums por defecto)
    Rareza(double multiplicador) {
        this.multiplicador = multiplicador;
    }

    // Getter para obtener el número cuando hagamos el cálculo matemático
    public double getMultiplicador() {
        return multiplicador;
    }
}