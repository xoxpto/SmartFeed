package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import model.ExigenciaNutriente;
import model.TipoAnimal;

/**
 * Responsável por gerir os tipos de animais em memória.
 * Agora também suporta persistência em ficheiro.
 *
 * Formato de cada linha:
 * nome;nutriente=min:max,nutriente=min:max,...
 * Exemplo:
 * Frango de corte;proteina=16:22,energia=10:14,fibra=0:7
 */
public class TipoAnimalRepository {

    private List<TipoAnimal> tiposAnimais;

    public TipoAnimalRepository() {
        this.tiposAnimais = new ArrayList<>();
    }

    public void adicionar(TipoAnimal tipoAnimal) {
        tiposAnimais.add(tipoAnimal);
    }

    public boolean removerPorNome(String nome) {
        return tiposAnimais.removeIf(t -> t.getNome().equalsIgnoreCase(nome));
    }

    public List<TipoAnimal> listarTodos() {
        return new ArrayList<>(tiposAnimais);
    }

    public TipoAnimal procurarPorNome(String nome) {
        for (TipoAnimal t : tiposAnimais) {
            if (t.getNome().equalsIgnoreCase(nome)) {
                return t;
            }
        }
        return null;
    }

    public boolean estaVazio() {
        return tiposAnimais.isEmpty();
    }

    // ----------------------------
    // Persistência em ficheiro
    // ----------------------------

    public void guardarEmFicheiro(String caminho) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminho))) {
            for (TipoAnimal t : tiposAnimais) {
                StringBuilder sb = new StringBuilder();
                sb.append(t.getNome());
                sb.append(";");

                List<ExigenciaNutriente> exigencias = t.getExigencias();
                for (int i = 0; i < exigencias.size(); i++) {
                    ExigenciaNutriente ex = exigencias.get(i);
                    sb.append(ex.getNutriente())
                      .append("=")
                      .append(ex.getMinimo())
                      .append(":")
                      .append(ex.getMaximo());
                    if (i < exigencias.size() - 1) {
                        sb.append(",");
                    }
                }

                writer.write(sb.toString());
                writer.newLine();
            }
        }
    }

    public void carregarDeFicheiro(String caminho) throws IOException {
        tiposAnimais.clear();

        File ficheiro = new File(caminho);
        if (!ficheiro.exists()) {
            // Sem ficheiro não é erro, só não há dados para carregar
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(ficheiro))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) continue;

                String[] partes = linha.split(";", 2);
                String nome = partes[0].trim();
                TipoAnimal tipo = new TipoAnimal(nome);

                if (partes.length > 1 && !partes[1].isBlank()) {
                    String exigParte = partes[1];
                    String[] exigArr = exigParte.split(",");
                    for (String exStr : exigArr) {
                        if (exStr.isBlank()) continue;

                        String[] nomeValor = exStr.split("=");
                        if (nomeValor.length != 2) continue;

                        String nutriente = nomeValor[0];
                        String[] minMax = nomeValor[1].split(":");
                        if (minMax.length != 2) continue;

                        double min = Double.parseDouble(minMax[0]);
                        double max = Double.parseDouble(minMax[1]);

                        ExigenciaNutriente exig = new ExigenciaNutriente(nutriente, min, max);
                        tipo.adicionarExigencia(exig);
                    }
                }

                tiposAnimais.add(tipo);
            }
        }
    }
}
