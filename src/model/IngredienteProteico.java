package model;

/**
 * Exemplo de herança: um tipo específico de Ingrediente
 * focado em proteína (ex: farelo de soja).
 */
public class IngredienteProteico extends Ingrediente {

    public IngredienteProteico(String nome, double precoPorKg, double proteina, double energia, double fibra) {
        super(nome, precoPorKg, proteina, energia, fibra);
    }

    @Override
    public String toString() {
        return "[Proteico] " + super.toString();
    }
}
