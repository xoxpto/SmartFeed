package model;

/**
 * Ingrediente focado em energia (ex: milho, óleos, etc.)
 * Apenas pré-configura nutrientes no Map dinâmico.
 */
public class IngredienteEnergetico extends Ingrediente {

    public IngredienteEnergetico(String nome, double precoPorKg,
                                 double proteina, double energia, double fibra) {

        super(nome, precoPorKg);

        // nutrientes base
        adicionarNutrienteExtra("proteina", proteina);
        adicionarNutrienteExtra("energia", energia);
        adicionarNutrienteExtra("fibra", fibra);
    }

    @Override
    public String toString() {
        return "[Energetico] " + super.toString();
    }
}
