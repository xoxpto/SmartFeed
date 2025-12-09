package service;

import java.util.List;
import model.FormulaRacao;
import model.Ingrediente;
import model.PorcaoIngrediente;
import model.TipoAnimal;

/**
 * Implementação simples do otimizador de fórmulas.
 * Nesta primeira versão, divide os ingredientes por partes iguais.
 * Mais tarde, podemos melhorar a lógica para tentar aproximar melhor
 * das exigências nutricionais.
 */
public class OtimizadorSimples implements OtimizadorFormula {

    @Override
    public FormulaRacao gerarFormula(TipoAnimal tipoAnimal, List<Ingrediente> ingredientesDisponiveis) {
        FormulaRacao formula = new FormulaRacao(tipoAnimal);

        if (ingredientesDisponiveis == null || ingredientesDisponiveis.isEmpty()) {
            return formula; // sem ingredientes, devolve fórmula vazia
        }

        // Proporção igual para todos (ex: 2 ingredientes -> 0.5 cada, 4 -> 0.25 cada, etc.)
        double proporcao = 1.0 / ingredientesDisponiveis.size();

        for (Ingrediente ing : ingredientesDisponiveis) {
            PorcaoIngrediente porcao = new PorcaoIngrediente(ing, proporcao);
            formula.adicionarPorcao(porcao);
        }

        return formula;
    }
}
