package model;

/**
 * Ingrediente focado em proteína (ex: farelo de soja).
 * Apenas pré-configura nutrientes no Map dinâmico.
 */
public class IngredienteProteico extends Ingrediente {

    public IngredienteProteico(String nome, double precoPorKg,
                               double proteina, double energia, double fibra) {

        super(nome, precoPorKg);

        // nutrientes base
        adicionarNutrienteExtra("proteina", proteina);
        adicionarNutrienteExtra("energia", energia);
        adicionarNutrienteExtra("fibra", fibra);
    }

    @Override
    public String toString() {
        return "[Proteico] " + super.toString();
    }
}

