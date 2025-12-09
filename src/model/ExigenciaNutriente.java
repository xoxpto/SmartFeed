package model;

/**
 * Representa uma exigência nutricional para um tipo de animal,
 * por exemplo: proteína entre 16 e 18%, fibra até 5%, etc.
 */
public class ExigenciaNutriente {

    private String nutriente; // ex: "proteina", "energia", "fibra"
    private double minimo;    // valor mínimo permitido
    private double maximo;    // valor máximo permitido

    public ExigenciaNutriente(String nutriente, double minimo, double maximo) {
        this.nutriente = nutriente;
        this.minimo = minimo;
        this.maximo = maximo;
    }

    public String getNutriente() {
        return nutriente;
    }

    public void setNutriente(String nutriente) {
        this.nutriente = nutriente;
    }

    public double getMinimo() {
        return minimo;
    }

    public void setMinimo(double minimo) {
        this.minimo = minimo;
    }

    public double getMaximo() {
        return maximo;
    }

    public void setMaximo(double maximo) {
        this.maximo = maximo;
    }

    @Override
    public String toString() {
        return nutriente + " [min=" + minimo + ", max=" + maximo + "]";
    }
}
