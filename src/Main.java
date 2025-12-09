import java.util.List;
import java.util.Scanner;
import java.io.IOException;

import service.RelatorioFormulaService;
import model.Ingrediente;
import model.IngredienteEnergetico;
import model.IngredienteProteico;
import model.ExigenciaNutriente;
import model.TipoAnimal;
import model.FormulaRacao;
import model.PorcaoIngrediente;
import model.IngredienteEnergetico;
import model.IngredienteProteico;


import repository.IngredienteRepository;
import repository.TipoAnimalRepository;

import service.OtimizadorFormula;
import service.OtimizadorInteligente;

public class Main {

    private static Scanner scanner = new Scanner(System.in);

    private static IngredienteRepository ingredienteRepo = new IngredienteRepository();
    private static TipoAnimalRepository tipoAnimalRepo = new TipoAnimalRepository();

    public static void main(String[] args) {

        // 1) Tentar carregar de ficheiros
        try {
            ingredienteRepo.carregarDeFicheiro("ingredientes.txt");
            tipoAnimalRepo.carregarDeFicheiro("animais.txt");
        } catch (IOException e) {
            System.out.println("Erro ao carregar dados dos ficheiros: " + e.getMessage());
        }

        // 2) Se não houver dados, usar dados de exemplo
        if (ingredienteRepo.estaVazio() || tipoAnimalRepo.estaVazio()) {
            System.out.println("A carregar dados de exemplo (não foram encontrados ficheiros de dados)...");
            carregarDadosExemplo();
        }

        boolean continuar = true;

        while (continuar) {
            mostrarMenuPrincipal();
            int opcao = lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1:
                    menuIngredientes();
                    break;
                case 2:
                    menuAnimais();
                    break;
                case 3:
                    menuGerarFormula();
                    break;
                case 0:
                    // Antes de sair, guardar os dados
                    try {
                        ingredienteRepo.guardarEmFicheiro("ingredientes.txt");
                        tipoAnimalRepo.guardarEmFicheiro("animais.txt");
                        System.out.println("Dados guardados com sucesso.");
                    } catch (IOException e) {
                        System.out.println("Erro ao guardar os dados: " + e.getMessage());
                    }

                    continuar = false;
                    System.out.println("A sair...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }


    // ----------------------------
    // MENU PRINCIPAL
    // ----------------------------
    private static void mostrarMenuPrincipal() {
        System.out.println("\n=== SmartFeed – Menu Principal ===");
        System.out.println("1. Gerir Ingredientes");
        System.out.println("2. Gerir Tipos de Animais");
        System.out.println("3. Gerar Fórmula de Ração");
        System.out.println("0. Sair");
    }

    // ----------------------------
    // SUBMENU INGREDIENTES
    // ----------------------------
    private static void menuIngredientes() {
        boolean voltar = false;

        while (!voltar) {
            System.out.println("\n=== Gestão de Ingredientes ===");
            System.out.println("1. Listar ingredientes");
            System.out.println("2. Adicionar ingrediente");
            System.out.println("3. Editar ingrediente");
            System.out.println("4. Remover ingrediente");
            System.out.println("0. Voltar");

            int opcao = lerInteiro("Opção: ");

            switch (opcao) {
                case 1:
                    listarIngredientes();
                    break;
                case 2:
                    adicionarIngrediente();
                    break;
                case 3:
                    editarIngrediente();
                    break;
                case 4:
                    removerIngrediente();
                    break;
                case 0:
                    voltar = true;
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void listarIngredientes() {
        System.out.println("\n=== Lista de Ingredientes ===");
        List<Ingrediente> lista = ingredienteRepo.listarTodos();

        if (lista.isEmpty()) {
            System.out.println("Não existem ingredientes registados.");
            return;
        }

        for (Ingrediente ing : lista) {
            System.out.println("- " + ing);
        }
    }

    private static void adicionarIngrediente() {
        System.out.println("\n=== Adicionar Ingrediente ===");

        String nome = lerLinha("Nome: ");
        double preco = lerDouble("Preço por kg: ");
        double prot = lerDouble("Proteína (%): ");
        double ener = lerDouble("Energia: ");
        double fib = lerDouble("Fibra (%): ");

        Ingrediente novo = new Ingrediente(nome, preco, prot, ener, fib);
        ingredienteRepo.adicionar(novo);

        System.out.println("Ingrediente adicionado com sucesso!");
    }

    private static void editarIngrediente() {
        System.out.println("\n=== Editar Ingrediente ===");
        String nome = lerLinha("Nome do ingrediente a editar: ");

        Ingrediente ing = ingredienteRepo.procurarPorNome(nome);

        if (ing == null) {
            System.out.println("Ingrediente não encontrado.");
            return;
        }

        System.out.println("Ingrediente atual: " + ing);

        String novoNome = lerLinha("Novo nome (ENTER para manter '" + ing.getNome() + "'): ");
        if (!novoNome.isBlank()) {
            ing.setNome(novoNome);
        }

        double novoPreco = lerDouble("Novo preço por kg (valor atual " + ing.getPrecoPorKg() + "): ");
        ing.setPrecoPorKg(novoPreco);

        double novaProt = lerDouble("Nova proteína (%) (valor atual " + ing.getProteina() + "): ");
        ing.setProteina(novaProt);

        double novaEner = lerDouble("Nova energia (valor atual " + ing.getEnergia() + "): ");
        ing.setEnergia(novaEner);

        double novaFib = lerDouble("Nova fibra (%) (valor atual " + ing.getFibra() + "): ");
        ing.setFibra(novaFib);

        System.out.println("Ingrediente atualizado com sucesso!");
    }

    private static void removerIngrediente() {
        System.out.println("\n=== Remover Ingrediente ===");
        String nome = lerLinha("Nome do ingrediente a remover: ");

        boolean removido = ingredienteRepo.removerPorNome(nome);

        if (removido) {
            System.out.println("Ingrediente removido com sucesso.");
        } else {
            System.out.println("Ingrediente não encontrado.");
        }
    }

    // ----------------------------
    // SUBMENU ANIMAIS
    // ----------------------------
    private static void menuAnimais() {
        boolean voltar = false;

        while (!voltar) {
            System.out.println("\n=== Gestão de Tipos de Animais ===");
            System.out.println("1. Listar animais");
            System.out.println("2. Adicionar animal");
            System.out.println("3. Adicionar exigência nutricional a um animal");
            System.out.println("4. Ver exigências de um animal");
            System.out.println("5. Remover animal");
            System.out.println("0. Voltar");

            int opcao = lerInteiro("Opção: ");

            switch (opcao) {
                case 1:
                    listarAnimais();
                    break;
                case 2:
                    adicionarAnimal();
                    break;
                case 3:
                    adicionarExigenciaAnimal();
                    break;
                case 4:
                    verExigenciasAnimal();
                    break;
                case 5:
                    removerAnimal();
                    break;
                case 0:
                    voltar = true;
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void listarAnimais() {
        System.out.println("\n=== Lista de Tipos de Animais ===");
        List<TipoAnimal> lista = tipoAnimalRepo.listarTodos();

        if (lista.isEmpty()) {
            System.out.println("Não existem tipos de animais registados.");
            return;
        }

        for (TipoAnimal t : lista) {
            System.out.println("- " + t.getNome());
        }
    }

    private static void adicionarAnimal() {
        System.out.println("\n=== Adicionar Tipo de Animal ===");

        String nome = lerLinha("Nome do tipo de animal (ex: Frango de corte): ");
        TipoAnimal novo = new TipoAnimal(nome);
        tipoAnimalRepo.adicionar(novo);

        System.out.println("Tipo de animal adicionado com sucesso!");
    }

    private static void adicionarExigenciaAnimal() {
        System.out.println("\n=== Adicionar Exigência Nutricional ===");
        String nomeAnimal = lerLinha("Nome do tipo de animal: ");

        TipoAnimal tipo = tipoAnimalRepo.procurarPorNome(nomeAnimal);
        if (tipo == null) {
            System.out.println("Tipo de animal não encontrado.");
            return;
        }

        String nutriente = lerLinha("Nome do nutriente (ex: proteina, energia, fibra): ");
        double minimo = lerDouble("Valor mínimo: ");
        double maximo = lerDouble("Valor máximo: ");

        ExigenciaNutriente exig = new ExigenciaNutriente(nutriente, minimo, maximo);
        tipo.adicionarExigencia(exig);

        System.out.println("Exigência adicionada com sucesso ao animal " + tipo.getNome() + ".");
    }

    private static void verExigenciasAnimal() {
        System.out.println("\n=== Ver Exigências de um Animal ===");
        String nomeAnimal = lerLinha("Nome do tipo de animal: ");

        TipoAnimal tipo = tipoAnimalRepo.procurarPorNome(nomeAnimal);
        if (tipo == null) {
            System.out.println("Tipo de animal não encontrado.");
            return;
        }

        List<ExigenciaNutriente> exigencias = tipo.getExigencias();
        if (exigencias.isEmpty()) {
            System.out.println("O animal " + tipo.getNome() + " não tem exigências registadas.");
            return;
        }

        System.out.println("Exigências nutricionais de " + tipo.getNome() + ":");
        for (ExigenciaNutriente ex : exigencias) {
            System.out.println("- " + ex);
        }
    }

    private static void removerAnimal() {
        System.out.println("\n=== Remover Tipo de Animal ===");
        String nomeAnimal = lerLinha("Nome do tipo de animal a remover: ");

        boolean removido = tipoAnimalRepo.removerPorNome(nomeAnimal);
        if (removido) {
            System.out.println("Tipo de animal removido com sucesso.");
        } else {
            System.out.println("Tipo de animal não encontrado.");
        }
    }

    // ----------------------------
    // SUBMENU GERAR FÓRMULA
    // ----------------------------
    private static void menuGerarFormula() {
        System.out.println("\n=== Gerar Fórmula Automática ===");

        List<TipoAnimal> animais = tipoAnimalRepo.listarTodos();
        List<Ingrediente> ingredientes = ingredienteRepo.listarTodos();

        if (animais.isEmpty()) {
            System.out.println("Não existem tipos de animais registados. Adicione primeiro em 'Gerir Tipos de Animais'.");
            return;
        }

        if (ingredientes.isEmpty()) {
            System.out.println("Não existem ingredientes registados. Adicione primeiro em 'Gerir Ingredientes'.");
            return;
        }

        // Mostrar animais disponíveis
        System.out.println("Escolha o tipo de animal:");
        for (int i = 0; i < animais.size(); i++) {
            System.out.println((i + 1) + ". " + animais.get(i).getNome());
        }
        System.out.println("0. Voltar");

        int opcao = lerInteiro("Opção: ");
        if (opcao == 0) {
            return;
        }

        if (opcao < 1 || opcao > animais.size()) {
            System.out.println("Opção inválida.");
            return;
        }

        TipoAnimal selecionado = animais.get(opcao - 1);

        // Gerar fórmula com todos os ingredientes disponíveis
        OtimizadorFormula otimizador = new OtimizadorInteligente();
        FormulaRacao formula = otimizador.gerarFormula(selecionado, ingredientes);

        // Usar o serviço de relatório
        RelatorioFormulaService relService = new RelatorioFormulaService();
        String relatorio = relService.gerarRelatorioTexto(formula, selecionado);

        // Mostrar na consola
        System.out.println();
        System.out.println(relatorio);

        // Perguntar se quer guardar em ficheiro
        String resposta = lerLinha("Deseja guardar este relatório num ficheiro? (s/n): ");
        if (resposta.equalsIgnoreCase("s")) {
            String caminho = lerLinha("Introduza o nome do ficheiro (ex: relatorio_frango.txt): ");
            try {
                relService.guardarRelatorioEmFicheiro(caminho, relatorio);
                System.out.println("Relatório guardado com sucesso em: " + caminho);
            } catch (Exception e) {
                System.out.println("Erro ao guardar o relatório: " + e.getMessage());
            }
        }
    }    // ----------------------------
    // MÉTODOS AUXILIARES LEITURA
    // ----------------------------
    private static int lerInteiro(String msg) {
        System.out.print(msg);
        while (!scanner.hasNextInt()) {
            System.out.print("Valor inválido. Tente novamente: ");
            scanner.next(); // descarta o que foi escrito
        }
        int valor = scanner.nextInt();
        scanner.nextLine(); // consumir ENTER pendente
        return valor;
    }

    private static double lerDouble(String msg) {
        System.out.print(msg);
        while (!scanner.hasNextDouble()) {
            System.out.print("Valor inválido. Tente novamente: ");
            scanner.next(); // descarta
        }
        double valor = scanner.nextDouble();
        scanner.nextLine(); // consumir ENTER pendente
        return valor;
    }

    private static String lerLinha(String msg) {
        System.out.print(msg);
        return scanner.nextLine();
    }

    // ----------------------------
    // CARREGAR DADOS DE EXEMPLO
    // ----------------------------
    private static void carregarDadosExemplo() {

        // Exemplo de herança: usamos subclasses de Ingrediente
        Ingrediente milho = new IngredienteEnergetico("Milho", 0.25, 8, 12, 2);
        Ingrediente soja = new IngredienteProteico("Farelo de soja", 0.4, 44, 10, 5);

        ingredienteRepo.adicionar(milho);
        ingredienteRepo.adicionar(soja);

        TipoAnimal frango = new TipoAnimal("Frango de corte");
        frango.adicionarExigencia(new ExigenciaNutriente("proteina", 16, 22));
        frango.adicionarExigencia(new ExigenciaNutriente("energia", 10, 14));
        frango.adicionarExigencia(new ExigenciaNutriente("fibra", 0, 7));

        tipoAnimalRepo.adicionar(frango);
    }
}
