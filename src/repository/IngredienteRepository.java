package repository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import model.Ingrediente;

/**
 * Repository responsible for managing ingredients in memory
 * and persisting them to a text file.
 *
 * File format (one ingredient per line):
 * Name;Price;nutrient=value;nutrient=value;...
 *
 * Example:
 * Milho;0.25;proteina=8;energia=12;fibra=2;vitaminaA=0.3
 */
public class IngredienteRepository {

    private List<Ingrediente> ingredientes;

    public IngredienteRepository() {
        this.ingredientes = new ArrayList<>();
    }

    // =====================
    // CRUD
    // =====================

    public void adicionar(Ingrediente ingrediente) {
        ingredientes.add(ingrediente);
    }

    public boolean removerPorNome(String nome) {
        return ingredientes.removeIf(i -> i.getNome().equalsIgnoreCase(nome));
    }

    public List<Ingrediente> listarTodos() {
        return new ArrayList<>(ingredientes);
    }

    public Ingrediente procurarPorNome(String nome) {
        return ingredientes.stream()
                .filter(i -> i.getNome().equalsIgnoreCase(nome))
                .findFirst()
                .orElse(null);
    }

    public boolean estaVazio() {
        return ingredientes.isEmpty();
    }

    // =====================
    // FILE SAVE
    // =====================

    public void guardarEmFicheiro(String caminho) throws IOException {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminho))) {
            for (Ingrediente ing : ingredientes) {

                StringBuilder linha = new StringBuilder();
                linha.append(ing.getNome())
                     .append(";")
                     .append(ing.getPrecoPorKg());

                for (Map.Entry<String, Double> entry : ing.getNutrientesExtra().entrySet()) {
                    linha.append(";")
                         .append(entry.getKey())
                         .append("=")
                         .append(entry.getValue());
                }

                writer.write(linha.toString());
                writer.newLine();
            }
        }
    }

    // =====================
    // FILE LOAD
    // =====================

    public void carregarDeFicheiro(String caminho) throws IOException {

        ingredientes.clear();
        File ficheiro = new File(caminho);

        if (!ficheiro.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(ficheiro))) {
            String linha;

            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) continue;

                String[] partes = linha.split(";");
                if (partes.length < 2) continue;

                String nome = partes[0];
                double preco = Double.parseDouble(partes[1].replace(",", "."));

                Ingrediente ing = new Ingrediente(nome, preco);

                for (int i = 2; i < partes.length; i++) {
                    String[] nv = partes[i].split("=");
                    if (nv.length != 2) continue;

                    String nutriente = nv[0];
                    double valor = Double.parseDouble(nv[1].replace(",", "."));

                    ing.adicionarNutrienteExtra(nutriente, valor);
                }

                ingredientes.add(ing);
            }
        }
    }
}
