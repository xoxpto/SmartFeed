package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import model.Ingrediente;
import model.IngredienteEnergetico;
import model.IngredienteProteico;

/**
 * Responsável por gerir os ingredientes em memória:
 * adicionar, remover, listar, procurar, etc.
 * Agora também suporta guardar/carregar de ficheiro.
 */
public class IngredienteRepository {

    private List<Ingrediente> ingredientes;

    public IngredienteRepository() {
        this.ingredientes = new ArrayList<>();
    }

    public void adicionar(Ingrediente ingrediente) {
        ingredientes.add(ingrediente);
    }

    public boolean removerPorNome(String nome) {
        return ingredientes.removeIf(i -> i.getNome().equalsIgnoreCase(nome));
    }

    public List<Ingrediente> listarTodos() {
        return new ArrayList<>(ingredientes); // devolve uma cópia para evitar modificações externas
    }

    public Ingrediente procurarPorNome(String nome) {
        for (Ingrediente i : ingredientes) {
            if (i.getNome().equalsIgnoreCase(nome)) {
                return i;
            }
        }
        return null; // não encontrado
    }

    public boolean estaVazio() {
        return ingredientes.isEmpty();
    }

    // ----------------------------
    // Persistência em ficheiro
    // Formato de cada linha:
    // tipo;nome;preco;proteina;energia;fibra
    // tipo = Energetico | Proteico | Simples
    // ----------------------------

    public void guardarEmFicheiro(String caminho) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminho))) {
            for (Ingrediente i : ingredientes) {

                String tipo;
                if (i instanceof IngredienteEnergetico) {
                    tipo = "Energetico";
                } else if (i instanceof IngredienteProteico) {
                    tipo = "Proteico";
                } else {
                    tipo = "Simples";
                }

                String linha = String.format("%s;%s;%f;%f;%f;%f",
                        tipo,
                        i.getNome(),
                        i.getPrecoPorKg(),
                        i.getProteina(),
                        i.getEnergia(),
                        i.getFibra());

                writer.write(linha);
                writer.newLine();
            }
        }
    }

    public void carregarDeFicheiro(String caminho) throws IOException {
        ingredientes.clear();

        File ficheiro = new File(caminho);
        if (!ficheiro.exists()) {
            // se o ficheiro não existir, não é erro: apenas não há nada para carregar
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(ficheiro))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) continue;

                String[] partes = linha.split(";");
                if (partes.length < 6) continue;

                String tipo = partes[0];
                String nome = partes[1];
                // Aceitar tanto vírgula como ponto como separador decimal
                double preco = Double.parseDouble(partes[2].replace(",", "."));
                double prot  = Double.parseDouble(partes[3].replace(",", "."));
                double ener  = Double.parseDouble(partes[4].replace(",", "."));
                double fib   = Double.parseDouble(partes[5].replace(",", "."));


                Ingrediente ing;
                switch (tipo) {
                    case "Energetico":
                        ing = new IngredienteEnergetico(nome, preco, prot, ener, fib);
                        break;
                    case "Proteico":
                        ing = new IngredienteProteico(nome, preco, prot, ener, fib);
                        break;
                    default:
                        ing = new Ingrediente(nome, preco, prot, ener, fib);
                        break;
                }

                ingredientes.add(ing);
            }
        }
    }
}
