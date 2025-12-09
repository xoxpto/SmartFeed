package model;

public class Ingrediente {

    private String nome;
    private double precoPorKg;
    private double proteina; // %
    private double energia;  // valor energético
    private double fibra;    // %

    public Ingrediente(String nome, double precoPorKg, double proteina, double energia, double fibra) {
        this.nome = nome;
        this.precoPorKg = precoPorKg;
        this.proteina = proteina;
        this.energia = energia;
        this.fibra = fibra;
    }

    // Getters e setters (encapsulamento)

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

    public double getProteina() {
        return proteina;
    }

    public void setProteina(double proteina) {
        this.proteina = proteina;
    }

    public double getEnergia() {
        return energia;
    }

    public void setEnergia(double energia) {
        this.energia = energia;
    }

    public double getFibra() {
        return fibra;
    }

    public void setFibra(double fibra) {
        this.fibra = fibra;
    }

    @Override
    public String toString() {
        return nome + " (Preço: " + precoPorKg + " €/kg)";
    }
}
