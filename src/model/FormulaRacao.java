package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Representa uma fórmula de ração para um determinado tipo de animal,
 * composta por várias porções de ingredientes.
 *
 * Agora suporta nutrientes dinâmicos (proteína, energia, fibra, vitaminas, etc.)
 */
public class FormulaRacao {

    private TipoAnimal tipoAnimal;
    private List<PorcaoIngrediente> porcoes;

    public FormulaRacao(TipoAnimal tipoAnimal) {
        this.tipoAnimal = tipoAnimal;
        this.porcoes = new ArrayList<>();
    }

    public TipoAnimal getTipoAnimal() {
        return tipoAnimal;
    }

    public List<PorcaoIngrediente> getPorcoes() {
        return porcoes;
    }

    public void adicionarPorcao(PorcaoIngrediente porcao) {
        this.porcoes.add(porcao);
    }

    public void removerPorcao(PorcaoIngrediente porcao) {
        this.porcoes.remove(porcao);
    }

    /**
     * Custo por kg da ração
     */
    public double calcularCustoPorKg() {
        double custo = 0.0;
        for (PorcaoIngrediente porcao : porcoes) {
            custo += porcao.getProporcao() * porcao.getIngrediente().getPrecoPorKg();
        }
        return custo;
    }

    /**
     * Calcula o valor total de um nutriente específico (ex: proteina, energia, vitaminaA)
     */
    public double calcularTotalNutriente(String nutriente) {
        double total = 0.0;
        String chave = nutriente.toLowerCase();

        for (PorcaoIngrediente porcao : porcoes) {
            Map<String, Double> nutrientes = porcao.getIngrediente().getNutrientesExtra();
            Double valor = nutrientes.get(chave);

            if (valor != null) {
                total += porcao.getProporcao() * valor;
            }
        }
        return total;
    }

    /**
     * Verifica se a fórmula cumpre todas as exigências nutricionais do animal
     */
    public boolean cumpreExigencias() {

        for (ExigenciaNutriente ex : tipoAnimal.getExigencias()) {
            String nutriente = ex.getNutriente().toLowerCase();
            double total = calcularTotalNutriente(nutriente);

            if (total < ex.getMinimo() || total > ex.getMaximo()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Formula para ").append(tipoAnimal.getNome()).append("\n");
        sb.append("Custo por kg: ").append(calcularCustoPorKg()).append("\n");

        sb.append("Nutrientes:\n");
        for (ExigenciaNutriente ex : tipoAnimal.getExigencias()) {
            double total = calcularTotalNutriente(ex.getNutriente());
            sb.append("- ")
              .append(ex.getNutriente())
              .append(": ")
              .append(total)
              .append("\n");
        }

        sb.append("Porções:\n").append(porcoes);
        return sb.toString();
    }
}
