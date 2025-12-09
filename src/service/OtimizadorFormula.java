package service;

import java.util.List;
import model.FormulaRacao;
import model.Ingrediente;
import model.TipoAnimal;

/**
 * Define o contrato para qualquer classe que saiba gerar
 * uma fórmula de ração para um determinado tipo de animal.
 */
public interface OtimizadorFormula {

    /**
     * Gera uma fórmula de ração para o tipo de animal indicado,
     * usando a lista de ingredientes disponível.
     */
    FormulaRacao gerarFormula(TipoAnimal tipoAnimal, List<Ingrediente> ingredientesDisponiveis);
}
