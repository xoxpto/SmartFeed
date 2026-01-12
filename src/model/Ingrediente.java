package model;

import java.util.HashMap;
import java.util.Map;

public class Ingrediente {

    private String nome;
    private double precoPorKg;

    // Nutrientes dinâmicos (proteina, energia, fibra, vitaminas, etc.)
    private Map<String, Double> nutrientesExtra;

    public Ingrediente(String nome, double precoPorKg) {
        this.nome = nome;
        this.precoPorKg = precoPorKg;
        this.nutrientesExtra = new HashMap<>();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPrecoPorKg() {
        return precoPorKg;
    }

    public void setPrecoPorKg(double precoPorKg) {
        this.precoPorKg = precoPorKg;
    }

    public Map<String, Double> getNutrientesExtra() {
        return nutrientesExtra;
    }

    public void adicionarNutrienteExtra(String nome, double valor) {
        nutrientesExtra.put(nome.toLowerCase(), valor);
    }

    public void removerNutrienteExtra(String nome) {
        nutrientesExtra.remove(nome.toLowerCase());
    }

    @Override
    public String toString() {
        return nome + " (" + precoPorKg + " €/kg)";
    }
}
