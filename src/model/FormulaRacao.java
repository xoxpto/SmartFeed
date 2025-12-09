package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma fórmula de ração para um determinado tipo de animal,
 * composta por várias porções de ingredientes.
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
     * Custo por kg da ração, com base na proporção e no preço por kg de cada ingrediente.
     */
    public double calcularCustoPorKg() {
        double custo = 0.0;
        for (PorcaoIngrediente porcao : porcoes) {
            custo += porcao.getProporcao() * porcao.getIngrediente().getPrecoPorKg();
        }
        return custo;
    }

    public double calcularProteinaTotal() {
        double total = 0.0;
        for (PorcaoIngrediente porcao : porcoes) {
            total += porcao.getProporcao() * porcao.getIngrediente().getProteina();
        }
        return total;
    }

    public double calcularEnergiaTotal() {
        double total = 0.0;
        for (PorcaoIngrediente porcao : porcoes) {
            total += porcao.getProporcao() * porcao.getIngrediente().getEnergia();
        }
        return total;
    }

    public double calcularFibraTotal() {
        double total = 0.0;
        for (PorcaoIngrediente porcao : porcoes) {
            total += porcao.getProporcao() * porcao.getIngrediente().getFibra();
        }
        return total;
    }
    
    public boolean cumpreExigencias() {
        double proteina = calcularProteinaTotal();
        double energia = calcularEnergiaTotal();
        double fibra = calcularFibraTotal();

        for (ExigenciaNutriente ex : tipoAnimal.getExigencias()) {
            String nomeNutriente = ex.getNutriente().toLowerCase();
            double valor;

            switch (nomeNutriente) {
                case "proteina":
                    valor = proteina;
                    break;
                case "energia":
                    valor = energia;
                    break;
                case "fibra":
                    valor = fibra;
                    break;
                default:
                    // se for um nutriente que ainda não tratamos, ignoramos
                    continue;
            }

            if (valor < ex.getMinimo() || valor > ex.getMaximo()) {
                return false; // basta falhar uma exigência
            }
        }

        return true; // se nenhuma falhar, cumpre todas
    }

    @Override
    public String toString() {
        return "FormulaRacao{" +
                "tipoAnimal=" + tipoAnimal.getNome() +
                ", custoPorKg=" + calcularCustoPorKg() +
                ", proteina=" + calcularProteinaTotal() +
                ", energia=" + calcularEnergiaTotal() +
                ", fibra=" + calcularFibraTotal() +
                ", porcoes=" + porcoes +
                '}';
    }
}
