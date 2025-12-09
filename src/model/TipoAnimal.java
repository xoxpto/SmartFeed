package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um tipo de animal (ex: frango de corte, vaca leiteira)
 * e guarda a lista de exigências nutricionais desse animal.
 */
public class TipoAnimal {

    private String nome;
    private List<ExigenciaNutriente> exigencias;

    public TipoAnimal(String nome) {
        this.nome = nome;
        this.exigencias = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<ExigenciaNutriente> getExigencias() {
        return exigencias;
    }

    public void adicionarExigencia(ExigenciaNutriente exigencia) {
        this.exigencias.add(exigencia);
    }

    public void removerExigencia(ExigenciaNutriente exigencia) {
        this.exigencias.remove(exigencia);
    }

    @Override
    public String toString() {
        return "TipoAnimal{" +
                "nome='" + nome + '\'' +
                ", exigencias=" + exigencias +
                '}';
    }
}
