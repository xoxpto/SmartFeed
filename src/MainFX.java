import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

import model.ExigenciaNutriente;
import model.FormulaRacao;
import model.Ingrediente;
import model.TipoAnimal;

import repository.IngredienteRepository;
import repository.TipoAnimalRepository;

import service.OtimizadorFormula;
import service.OtimizadorInteligente;
import service.RelatorioFormulaService;

public class MainFX extends Application {

    private final IngredienteRepository ingredienteRepo = new IngredienteRepository();
    private final TipoAnimalRepository tipoAnimalRepo = new TipoAnimalRepository();
    private final OtimizadorFormula otimizador = new OtimizadorInteligente();
    private final RelatorioFormulaService relatorioService = new RelatorioFormulaService();

    private TextArea txtRelatorio;

    private TableView<Ingrediente> tabelaIngredientes;
    private ObservableList<Ingrediente> dadosIngredientes;

    @Override
    public void start(Stage primaryStage) {

        carregarDados();

        TabPane tabPane = new TabPane();

        Tab tabFormula = new Tab("Formula");
        tabFormula.setClosable(false);
        tabFormula.setContent(criarTabFormula());

        Tab tabIngredientes = new Tab("Ingredients");
        tabIngredientes.setClosable(false);
        tabIngredientes.setContent(criarTabIngredientes());

        Tab tabAnimais = new Tab("Animals");
        tabAnimais.setClosable(false);
        tabAnimais.setContent(criarTabAnimais());

        tabPane.getTabs().addAll(tabFormula, tabIngredientes, tabAnimais);

        Scene scene = new Scene(tabPane, 900, 600);

        primaryStage.setTitle("SmartFeed – JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // =======================================================
    // TAB 1 — FORMULA GENERATOR
    // =======================================================
    private Parent criarTabFormula() {

        Label lblTitulo = new Label("Feed Formula Generator");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label lblDescricao = new Label(
                "Select an animal type and generate an optimized feed formula\n" +
                "based on nutritional requirements and ingredient costs."
        );

        Label lblAnimal = new Label("Animal type:");
        lblAnimal.setStyle("-fx-font-weight: bold;");

        ComboBox<TipoAnimal> cmbAnimais = new ComboBox<>();
        cmbAnimais.getItems().setAll(tipoAnimalRepo.listarTodos());
        cmbAnimais.setPrefWidth(250);

        cmbAnimais.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(TipoAnimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNome());
            }
        });

        cmbAnimais.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(TipoAnimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNome());
            }
        });

        Button btnGerar = new Button("Generate feed formula");
        btnGerar.setPrefWidth(220);
        btnGerar.setStyle("-fx-font-weight: bold;");
        btnGerar.setOnAction(e -> gerarFormula(cmbAnimais.getValue()));

        txtRelatorio = new TextArea();
        txtRelatorio.setEditable(false);
        txtRelatorio.setWrapText(true);
        txtRelatorio.setPrefHeight(320);

        VBox layout = new VBox(
                12,
                lblTitulo,
                lblDescricao,
                new Separator(),
                lblAnimal,
                cmbAnimais,
                btnGerar,
                new Separator(),
                txtRelatorio
        );

        layout.setPadding(new Insets(20));
        return layout;
    }

    private void gerarFormula(TipoAnimal selecionado) {
        if (selecionado == null) {
            mostrarAlerta("Select an animal type.");
            return;
        }

        List<Ingrediente> ingredientes = ingredienteRepo.listarTodos();
        if (ingredientes.isEmpty()) {
            mostrarAlerta("No ingredients found.");
            return;
        }

        FormulaRacao formula = otimizador.gerarFormula(selecionado, ingredientes);
        String relatorio = relatorioService.gerarRelatorioTexto(formula, selecionado);

        txtRelatorio.setText(relatorio);
    }

    // =======================================================
    // TAB 2 — INGREDIENTS (DINÂMICO)
    // =======================================================
    private Parent criarTabIngredientes() {

        Label lblTitulo = new Label("Ingredient Management");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label lblDescricao = new Label(
                "Add ingredients and manage their nutrients (protein, energy, fiber, vitamins, etc.)"
        );

        tabelaIngredientes = new TableView<>();
        dadosIngredientes = FXCollections.observableArrayList(ingredienteRepo.listarTodos());
        tabelaIngredientes.setItems(dadosIngredientes);
        tabelaIngredientes.setPrefHeight(320);

        TableColumn<Ingrediente, String> colNome = new TableColumn<>("Name");
        colNome.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNome()));

        TableColumn<Ingrediente, String> colPreco = new TableColumn<>("Price / Kg");
        colPreco.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("%.3f", data.getValue().getPrecoPorKg()))
        );

        TableColumn<Ingrediente, String> colNutrientes = new TableColumn<>("Nutrients");
        colNutrientes.setCellValueFactory(data -> {
            Ingrediente ing = data.getValue();
            if (ing.getNutrientesExtra() == null || ing.getNutrientesExtra().isEmpty()) {
                return new SimpleStringProperty("(none)");
            }
            StringBuilder sb = new StringBuilder();
            ing.getNutrientesExtra().forEach((k, v) -> sb.append(k).append("=").append(v).append("  "));
            return new SimpleStringProperty(sb.toString().trim());
        });

        tabelaIngredientes.getColumns().setAll(colNome, colPreco, colNutrientes);
        tabelaIngredientes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // --- Form add (nome + preço) ---
        TextField txtNome = new TextField();
        txtNome.setPromptText("Name");

        TextField txtPreco = new TextField();
        txtPreco.setPromptText("Price / Kg");

        Button btnAdicionar = new Button("Add ingredient");
        btnAdicionar.setOnAction(e -> {
            try {
                String nome = txtNome.getText().trim();
                if (nome.isEmpty()) {
                    mostrarAlerta("Name is required.");
                    return;
                }

                double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
                Ingrediente novo = new Ingrediente(nome, preco);

                ingredienteRepo.adicionar(novo);
                ingredienteRepo.guardarEmFicheiro("ingredientes.txt");

                atualizarTabelaIngredientes();
                txtNome.clear();
                txtPreco.clear();

            } catch (Exception ex) {
                mostrarAlerta("Invalid values.");
            }
        });

        // --- Buttons ---
        Button btnEditar = new Button("Edit selected");
        btnEditar.setOnAction(e -> editarIngredienteSelecionado());

        Button btnNutrientes = new Button("Manage nutrients");
        btnNutrientes.setOnAction(e -> {
            Ingrediente ing = tabelaIngredientes.getSelectionModel().getSelectedItem();
            if (ing == null) {
                mostrarAlerta("Select an ingredient first.");
                return;
            }
            abrirPopupNutrientesIngrediente(ing);
        });

        Button btnRemover = new Button("Remove selected");
        btnRemover.setOnAction(e -> removerIngrediente());

        HBox form = new HBox(10, txtNome, txtPreco, btnAdicionar);
        HBox botoes = new HBox(10, btnEditar, btnNutrientes, btnRemover);

        VBox layout = new VBox(
                12,
                lblTitulo,
                lblDescricao,
                new Separator(),
                tabelaIngredientes,
                botoes,
                new Separator(),
                form
        );

        layout.setPadding(new Insets(15));
        return layout;
    }

    private void abrirPopupNutrientesIngrediente(Ingrediente ing) {

        Stage popup = new Stage();
        popup.setTitle("Nutrients - " + ing.getNome());

        TextArea lista = new TextArea();
        lista.setEditable(false);

        Runnable refresh = () -> {
            StringBuilder sb = new StringBuilder();
            if (ing.getNutrientesExtra().isEmpty()) {
                sb.append("(no nutrients)");
            } else {
                ing.getNutrientesExtra().forEach((k, v) -> sb.append(k).append(" = ").append(v).append("\n"));
            }
            lista.setText(sb.toString());
        };

        refresh.run();

        TextField txtNome = new TextField();
        txtNome.setPromptText("Nutrient name (e.g. proteina, energia, fibra, vitaminaA)");

        TextField txtValor = new TextField();
        txtValor.setPromptText("Value");

        Button btnAdd = new Button("Add / Update");
        btnAdd.setOnAction(e -> {
            try {
                String n = txtNome.getText().trim();
                if (n.isEmpty()) {
                    mostrarAlerta("Nutrient name is required.");
                    return;
                }

                double v = Double.parseDouble(txtValor.getText().replace(",", "."));
                ing.adicionarNutrienteExtra(n, v);

                ingredienteRepo.guardarEmFicheiro("ingredientes.txt");
                refresh.run();
                atualizarTabelaIngredientes();

                txtNome.clear();
                txtValor.clear();
            } catch (Exception ex) {
                mostrarAlerta("Invalid value.");
            }
        });

        Button btnRemove = new Button("Remove nutrient");
        btnRemove.setOnAction(e -> {
            String n = txtNome.getText().trim();
            if (n.isEmpty()) {
                mostrarAlerta("Write the nutrient name to remove.");
                return;
            }
            ing.removerNutrienteExtra(n);
            try {
                ingredienteRepo.guardarEmFicheiro("ingredientes.txt");
            } catch (IOException ignored) {}
            refresh.run();
            atualizarTabelaIngredientes();
        });

        VBox layout = new VBox(
                10,
                lista,
                new Label("Nutrient name:"), txtNome,
                new Label("Value:"), txtValor,
                new HBox(10, btnAdd, btnRemove)
        );
        layout.setPadding(new Insets(12));

        popup.setScene(new Scene(layout, 360, 420));
        popup.show();
    }

    private void removerIngrediente() {
        Ingrediente ing = tabelaIngredientes.getSelectionModel().getSelectedItem();
        if (ing == null) {
            mostrarAlerta("Select an ingredient first.");
            return;
        }

        ingredienteRepo.removerPorNome(ing.getNome());
        atualizarTabelaIngredientes();

        try {
            ingredienteRepo.guardarEmFicheiro("ingredientes.txt");
        } catch (IOException ignored) {}
    }

    private void editarIngredienteSelecionado() {

        Ingrediente ing = tabelaIngredientes.getSelectionModel().getSelectedItem();
        if (ing == null) {
            mostrarAlerta("Select an ingredient first.");
            return;
        }

        Stage janela = new Stage();
        janela.setTitle("Edit: " + ing.getNome());

        TextField txtNome = new TextField(ing.getNome());
        TextField txtPreco = new TextField(String.valueOf(ing.getPrecoPorKg()));

        Button btnGuardar = new Button("Save");
        btnGuardar.setOnAction(e -> {
            try {
                String novoNome = txtNome.getText().trim();
                if (novoNome.isEmpty()) {
                    mostrarAlerta("Name is required.");
                    return;
                }

                ing.setNome(novoNome);
                ing.setPrecoPorKg(Double.parseDouble(txtPreco.getText().replace(",", ".")));

                atualizarTabelaIngredientes();
                ingredienteRepo.guardarEmFicheiro("ingredientes.txt");
                janela.close();

            } catch (Exception ex) {
                mostrarAlerta("Error saving changes.");
            }
        });

        Button btnNutrientes = new Button("Manage nutrients");
        btnNutrientes.setOnAction(e -> abrirPopupNutrientesIngrediente(ing));

        VBox layout = new VBox(
                10,
                new Label("Name:"), txtNome,
                new Label("Price / Kg:"), txtPreco,
                new HBox(10, btnGuardar, btnNutrientes)
        );
        layout.setPadding(new Insets(10));

        janela.setScene(new Scene(layout, 360, 200));
        janela.show();
    }

    private void atualizarTabelaIngredientes() {
        dadosIngredientes.setAll(ingredienteRepo.listarTodos());
    }

    // =======================================================
    // TAB 3 — ANIMALS + REQUIREMENTS
    // =======================================================
    private Parent criarTabAnimais() {

        ListView<TipoAnimal> listaAnimais = new ListView<>();
        listaAnimais.getItems().addAll(tipoAnimalRepo.listarTodos());

        TextArea detalhes = new TextArea();
        detalhes.setEditable(false);
        detalhes.setWrapText(true);

        listaAnimais.getSelectionModel().selectedItemProperty().addListener((obs, oldV, novoV) -> {
            if (novoV == null) {
                detalhes.clear();
                return;
            }
            atualizarDetalhesAnimal(novoV, detalhes);
        });

        TextField txtNomeAnimal = new TextField();
        txtNomeAnimal.setPromptText("Animal name");

        Button btnAdicionar = new Button("Add animal");
        btnAdicionar.setOnAction(e -> {
            String nome = txtNomeAnimal.getText().trim();
            if (nome.isEmpty()) {
                mostrarAlerta("Animal name is required.");
                return;
            }

            TipoAnimal novo = new TipoAnimal(nome);
            tipoAnimalRepo.adicionar(novo);
            listaAnimais.getItems().add(novo);
            txtNomeAnimal.clear();

            try {
                tipoAnimalRepo.guardarEmFicheiro("animais.txt");
            } catch (IOException ignored) {}
        });

        Button btnRemover = new Button("Remove selected");
        btnRemover.setOnAction(e -> {
            TipoAnimal selecionado = listaAnimais.getSelectionModel().getSelectedItem();
            if (selecionado == null) {
                mostrarAlerta("Select an animal to remove.");
                return;
            }

            tipoAnimalRepo.removerPorNome(selecionado.getNome());
            listaAnimais.getItems().remove(selecionado);
            detalhes.clear();

            try {
                tipoAnimalRepo.guardarEmFicheiro("animais.txt");
            } catch (IOException ignored) {}
        });

        Button btnAddExigencia = new Button("Add nutritional requirement");
        btnAddExigencia.setOnAction(e -> {
            TipoAnimal selecionado = listaAnimais.getSelectionModel().getSelectedItem();
            if (selecionado == null) {
                mostrarAlerta("Select an animal first.");
                return;
            }
            abrirPopupAdicionarExigencia(selecionado, detalhes);
        });

        VBox controles = new VBox(
                10,
                new Label("Manage animals"),
                txtNomeAnimal,
                btnAdicionar,
                btnRemover,
                new Separator(),
                btnAddExigencia
        );
        controles.setPadding(new Insets(10));

        SplitPane split = new SplitPane(listaAnimais, detalhes);
        split.setDividerPositions(0.35);

        VBox layout = new VBox(10, split, controles);
        layout.setPadding(new Insets(10));

        return layout;
    }

    private void atualizarDetalhesAnimal(TipoAnimal animal, TextArea detalhes) {

        StringBuilder sb = new StringBuilder();
        sb.append("Nutritional requirements for ")
                .append(animal.getNome())
                .append(":\n\n");

        if (animal.getExigencias().isEmpty()) {
            sb.append("(No requirements defined)");
        } else {
            for (ExigenciaNutriente ex : animal.getExigencias()) {
                sb.append("- ")
                        .append(ex.getNutriente())
                        .append(" (min=")
                        .append(ex.getMinimo())
                        .append(", max=")
                        .append(ex.getMaximo())
                        .append(")\n");
            }
        }

        detalhes.setText(sb.toString());
    }

    private void abrirPopupAdicionarExigencia(TipoAnimal animal, TextArea detalhes) {

        Stage popup = new Stage();
        popup.setTitle("Add nutritional requirement");

        TextField txtNutriente = new TextField();
        txtNutriente.setPromptText("Nutrient name (e.g. proteina, energia, fibra, vitaminaA)");

        TextField txtMin = new TextField();
        txtMin.setPromptText("Minimum value");

        TextField txtMax = new TextField();
        txtMax.setPromptText("Maximum value");

        Button btnGuardar = new Button("Save");
        btnGuardar.setOnAction(e -> {
            try {
                String nutriente = txtNutriente.getText().trim();
                double min = Double.parseDouble(txtMin.getText().replace(",", "."));
                double max = Double.parseDouble(txtMax.getText().replace(",", "."));

                if (nutriente.isEmpty()) {
                    mostrarAlerta("Nutrient name is required.");
                    return;
                }

                if (min > max) {
                    mostrarAlerta("Min cannot be greater than max.");
                    return;
                }

                animal.adicionarExigencia(new ExigenciaNutriente(nutriente, min, max));
                tipoAnimalRepo.guardarEmFicheiro("animais.txt");

                atualizarDetalhesAnimal(animal, detalhes);
                popup.close();

            } catch (Exception ex) {
                mostrarAlerta("Invalid values.");
            }
        });

        VBox layout = new VBox(
                10,
                new Label("Nutrient name:"), txtNutriente,
                new Label("Minimum value:"), txtMin,
                new Label("Maximum value:"), txtMax,
                btnGuardar
        );
        layout.setPadding(new Insets(10));

        popup.setScene(new Scene(layout, 320, 300));
        popup.show();
    }

    // =======================================================
    // LOAD / SAVE
    // =======================================================
    private void carregarDados() {

        try {
            ingredienteRepo.carregarDeFicheiro("ingredientes.txt");
            tipoAnimalRepo.carregarDeFicheiro("animais.txt");
        } catch (IOException ignored) {}

        if (ingredienteRepo.estaVazio() || tipoAnimalRepo.estaVazio()) {
            carregarDadosExemplo();

            try {
                ingredienteRepo.guardarEmFicheiro("ingredientes.txt");
                tipoAnimalRepo.guardarEmFicheiro("animais.txt");
            } catch (IOException ignored) {}
        }
    }

    private void carregarDadosExemplo() {

    // =========================
    // INGREDIENTES BASE
    // =========================

    Ingrediente milho = new Ingrediente("Milho", 0.25);
    milho.adicionarNutrienteExtra("proteina", 8);
    milho.adicionarNutrienteExtra("energia", 12);
    milho.adicionarNutrienteExtra("fibra", 2);

    Ingrediente soja = new Ingrediente("Farelo de soja", 0.40);
    soja.adicionarNutrienteExtra("proteina", 44);
    soja.adicionarNutrienteExtra("energia", 10);
    soja.adicionarNutrienteExtra("fibra", 5);

    Ingrediente trigo = new Ingrediente("Trigo", 0.30);
    trigo.adicionarNutrienteExtra("proteina", 12);
    trigo.adicionarNutrienteExtra("energia", 11);
    trigo.adicionarNutrienteExtra("fibra", 3);

    Ingrediente cevada = new Ingrediente("Cevada", 0.28);
    cevada.adicionarNutrienteExtra("proteina", 11);
    cevada.adicionarNutrienteExtra("energia", 10);
    cevada.adicionarNutrienteExtra("fibra", 5);

    Ingrediente farinhaPeixe = new Ingrediente("Farinha de peixe", 0.90);
    farinhaPeixe.adicionarNutrienteExtra("proteina", 60);
    farinhaPeixe.adicionarNutrienteExtra("energia", 12);
    farinhaPeixe.adicionarNutrienteExtra("fibra", 1);
    farinhaPeixe.adicionarNutrienteExtra("vitaminaA", 0.8);

    ingredienteRepo.adicionar(milho);
    ingredienteRepo.adicionar(soja);
    ingredienteRepo.adicionar(trigo);
    ingredienteRepo.adicionar(cevada);
    ingredienteRepo.adicionar(farinhaPeixe);

    // =========================
    // ANIMAIS BASE
    // =========================

    TipoAnimal frango = new TipoAnimal("Frango de corte");
    frango.adicionarExigencia(new ExigenciaNutriente("proteina", 16, 22));
    frango.adicionarExigencia(new ExigenciaNutriente("energia", 10, 14));
    frango.adicionarExigencia(new ExigenciaNutriente("fibra", 0, 7));

    TipoAnimal porco = new TipoAnimal("Porco");
    porco.adicionarExigencia(new ExigenciaNutriente("proteina", 14, 20));
    porco.adicionarExigencia(new ExigenciaNutriente("energia", 9, 13));
    porco.adicionarExigencia(new ExigenciaNutriente("fibra", 2, 6));

    TipoAnimal vaca = new TipoAnimal("Vaca");
    vaca.adicionarExigencia(new ExigenciaNutriente("proteina", 12, 18));
    vaca.adicionarExigencia(new ExigenciaNutriente("energia", 8, 12));
    vaca.adicionarExigencia(new ExigenciaNutriente("fibra", 10, 25));

    TipoAnimal ovelha = new TipoAnimal("Ovelha");
    ovelha.adicionarExigencia(new ExigenciaNutriente("proteina", 10, 16));
    ovelha.adicionarExigencia(new ExigenciaNutriente("energia", 8, 12));
    ovelha.adicionarExigencia(new ExigenciaNutriente("fibra", 12, 28));

    TipoAnimal peixe = new TipoAnimal("Peixe");
    peixe.adicionarExigencia(new ExigenciaNutriente("proteina", 35, 55));
    peixe.adicionarExigencia(new ExigenciaNutriente("energia", 10, 14));

    tipoAnimalRepo.adicionar(frango);
    tipoAnimalRepo.adicionar(porco);
    tipoAnimalRepo.adicionar(vaca);
    tipoAnimalRepo.adicionar(ovelha);
    tipoAnimalRepo.adicionar(peixe);
    }

    private void mostrarAlerta(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
