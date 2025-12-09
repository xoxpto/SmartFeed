package service;

import java.util.List;

import model.FormulaRacao;
import model.Ingrediente;
import model.PorcaoIngrediente;
import model.TipoAnimal;

/**
 * Otimizador "inteligente" que tenta encontrar a melhor combinação
 * de proporções para DOIS ingredientes, de forma a:
 *  - cumprir as exigências nutricionais do tipo de animal, se possível;
 *  - minimizar o custo por kg da ração.
 *
 * Faz uma pesquisa exaustiva com passos de 1% (0.00, 0.01, 0.02, ..., 1.00)
 * para a proporção do primeiro ingrediente.
 */
public class OtimizadorInteligente implements OtimizadorFormula {

    @Override
    public FormulaRacao gerarFormula(TipoAnimal tipoAnimal, List<Ingrediente> ingredientesDisponiveis) {

        // Verificações básicas
        if (ingredientesDisponiveis == null || ingredientesDisponiveis.isEmpty()) {
            return new FormulaRacao(tipoAnimal);
        }

        // Se só há 1 ingrediente, não há muito a otimizar: 100% desse ingrediente
        if (ingredientesDisponiveis.size() == 1) {
            FormulaRacao formulaUnica = new FormulaRacao(tipoAnimal);
            formulaUnica.adicionarPorcao(
                    new PorcaoIngrediente(ingredientesDisponiveis.get(0), 1.0)
            );
            return formulaUnica;
        }

        // Para já vamos otimizar apenas com os dois primeiros ingredientes.
        Ingrediente ingA = ingredientesDisponiveis.get(0);
        Ingrediente ingB = ingredientesDisponiveis.get(1);

        FormulaRacao melhorFormulaValida = null;
        double melhorCustoValida = Double.MAX_VALUE;

        FormulaRacao formulaMaisBarata = null;
        double menorCustoEncontrado = Double.MAX_VALUE;

        // Loop de 0% a 100% para o primeiro ingrediente, em passos de 1%
        for (int i = 0; i <= 100; i++) {
            double proporcaoA = i / 100.0;        // ex: 0.00, 0.01, ..., 1.00
            double proporcaoB = 1.0 - proporcaoA; // o resto para o segundo ingrediente

            // Construir fórmula com estas proporções
            FormulaRacao formula = new FormulaRacao(tipoAnimal);
            formula.adicionarPorcao(new PorcaoIngrediente(ingA, proporcaoA));
            formula.adicionarPorcao(new PorcaoIngrediente(ingB, proporcaoB));

            double custo = formula.calcularCustoPorKg();

            // Guardar a fórmula mais barata, mesmo que não seja válida (fallback)
            if (custo < menorCustoEncontrado) {
                menorCustoEncontrado = custo;
                formulaMaisBarata = formula;
            }

            // Se a fórmula cumpre as exigências e é mais barata do que a melhor válida anterior
            if (formula.cumpreExigencias() && custo < melhorCustoValida) {
                melhorCustoValida = custo;
                melhorFormulaValida = formula;
            }
        }

        // Se encontrámos pelo menos uma fórmula válida, devolvemos a válida mais barata
        if (melhorFormulaValida != null) {
            return melhorFormulaValida;
        }

        // Caso contrário, devolvemos a fórmula mais barata encontrada (mesmo que não cumpra)
        return formulaMaisBarata;
    }
}
