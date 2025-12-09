package model;

/**
 * Representa a participação de um ingrediente numa fórmula de ração.
 * A proporção é um valor entre 0 e 1 (ex: 0.25 = 25%).
 */
public class PorcaoIngrediente {

    private Ingrediente ingrediente;
    private double proporcao; // entre 0 e 1

    public PorcaoIngrediente(Ingrediente ingrediente, double proporcao) {
        if (proporcao < 0 || proporcao > 1) {
            throw new IllegalArgumentException("A proporção deve estar entre 0 e 1.");
        }
        this.ingrediente = ingrediente;
        this.proporcao = proporcao;
    }

    public Ingrediente getIngrediente() {
        return ingrediente;
    }

    public void setIngrediente(Ingrediente ingrediente) {
        this.ingrediente = ingrediente;
    }

    public double getProporcao() {
        return proporcao;
    }

    public void setProporcao(double proporcao) {
        if (proporcao < 0 || proporcao > 1) {
            throw new IllegalArgumentException("A proporção deve estar entre 0 e 1.");
        }
        this.proporcao = proporcao;
    }

    @Override
    public String toString() {
        return ingrediente.getNome() + " (" + (proporcao * 100) + "%)";
    }
}
