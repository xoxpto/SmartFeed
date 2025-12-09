package model;

/**
 * Exemplo de herança: um tipo específico de Ingrediente
 * focado em energia (ex: milho, óleo, etc.).
 */
public class IngredienteEnergetico extends Ingrediente {

    public IngredienteEnergetico(String nome, double precoPorKg, double proteina, double energia, double fibra) {
        super(nome, precoPorKg, proteina, energia, fibra);
    }

    @Override
    public String toString() {
        return "[Energetico] " + super.toString();
    }
}
