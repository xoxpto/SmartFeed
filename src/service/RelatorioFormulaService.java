package service;

import java.io.FileWriter;
import java.io.IOException;

import model.FormulaRacao;
import model.PorcaoIngrediente;
import model.TipoAnimal;

/**
 * Responsável por gerar relatórios (em texto) sobre as fórmulas de ração.
 */
public class RelatorioFormulaService {

    public String gerarRelatorioTexto(FormulaRacao formula, TipoAnimal animal) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== Relatório da Fórmula de Ração ===\n");
        sb.append("Animal: ").append(animal.getNome()).append("\n\n");

        sb.append("Ingredientes e proporções:\n");
        for (PorcaoIngrediente p : formula.getPorcoes()) {
            sb.append(String.format("- %s: %.2f%%%n",
                    p.getIngrediente().getNome(),
                    p.getProporcao() * 100));
        }

        sb.append(String.format("%nCusto por Kg: %.4f%n", formula.calcularCustoPorKg()));
        sb.append(String.format("Proteína: %.2f%n", formula.calcularProteinaTotal()));
        sb.append(String.format("Energia: %.2f%n", formula.calcularEnergiaTotal()));
        sb.append(String.format("Fibra: %.2f%n", formula.calcularFibraTotal()));

        if (formula.cumpreExigencias()) {
            sb.append("\nA fórmula CUMPRE as exigências nutricionais de ")
              .append(animal.getNome())
              .append(".\n");
        } else {
            sb.append("\nA fórmula NÃO cumpre as exigências nutricionais de ")
              .append(animal.getNome())
              .append(".\n");
        }

        return sb.toString();
    }

    public void guardarRelatorioEmFicheiro(String caminho, String conteudo) throws IOException {
        try (FileWriter writer = new FileWriter(caminho)) {
            writer.write(conteudo);
        }
    }
}
