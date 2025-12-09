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
import model.IngredienteEnergetico;
import model.IngredienteProteico;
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

        Tab tabFormula = new Tab("Fórmula");
        tabFormula.setClosable(false);
        tabFormula.setContent(criarTabFormula());

        Tab tabIngredientes = new Tab("Ingredientes");
        tabIngredientes.setClosable(false);
        tabIngredientes.setContent(criarTabIngredientes());

        Tab tabAnimais = new Tab("Animais");
        tabAnimais.setClosable(false);
        tabAnimais.setContent(criarTabAnimais());

        tabPane.getTabs().addAll(tabFormula, tabIngredientes, tabAnimais);

        Scene scene = new Scene(tabPane, 900, 600);

        primaryStage.setTitle("SmartFeed – Interface Gráfica");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // =======================================================
    // TAB 1 — GERADOR DE FÓRMULAS
    // =======================================================
    private Parent criarTabFormula() {

        Label lblTitulo = new Label("Gerador de Fórmulas de Ração");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label lblAnimal = new Label("Tipo de animal:");

        ComboBox<TipoAnimal> cmbAnimais = new ComboBox<>();
        cmbAnimais.getItems().addAll(tipoAnimalRepo.listarTodos());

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

        Button btnGerar = new Button("Gerar fórmula");
        btnGerar.setOnAction(e -> gerarFormula(cmbAnimais.getValue()));

        txtRelatorio = new TextArea();
        txtRelatorio.setEditable(false);
        txtRelatorio.setWrapText(true);

        VBox vbox = new VBox(10, lblTitulo, lblAnimal, cmbAnimais, btnGerar, txtRelatorio);
        vbox.setPadding(new Insets(15));

        return vbox;
    }

    private void gerarFormula(TipoAnimal selecionado) {
        if (selecionado == null) {
            mostrarAlerta("Selecione um tipo de animal.");
            return;
        }

        List<Ingrediente> ingredientes = ingredienteRepo.listarTodos();
        if (ingredientes.isEmpty()) {
            mostrarAlerta("Não existem ingredientes registados.");
            return;
        }

        FormulaRacao formula = otimizador.gerarFormula(selecionado, ingredientes);
        String relatorio = relatorioService.gerarRelatorioTexto(formula, selecionado);

        txtRelatorio.setText(relatorio);
    }

    // =======================================================
    // TAB 2 — INGREDIENTES
    // =======================================================
    private Parent criarTabIngredientes() {

        tabelaIngredientes = new TableView<>();
        dadosIngredientes = FXCollections.observableArrayList(ingredienteRepo.listarTodos());
        tabelaIngredientes.setItems(dadosIngredientes);

        TableColumn<Ingrediente, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNome()));

        TableColumn<Ingrediente, String> colPreco = new TableColumn<>("Preço/kg");
        colPreco.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("%.3f", data.getValue().getPrecoPorKg())
        ));

        TableColumn<Ingrediente, String> colProt = new TableColumn<>("Proteína (%)");
        colProt.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("%.2f", data.getValue().getProteina())
        ));

        TableColumn<Ingrediente, String> colEner = new TableColumn<>("Energia");
        colEner.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("%.2f", data.getValue().getEnergia())
        ));

        TableColumn<Ingrediente, String> colFibra = new TableColumn<>("Fibra (%)");
        colFibra.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("%.2f", data.getValue().getFibra())
        ));

        tabelaIngredientes.getColumns().addAll(colNome, colPreco, colProt, colEner, colFibra);
        tabelaIngredientes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TextField txtNome = new TextField();
        txtNome.setPromptText("Nome");

        TextField txtPreco = new TextField();
        txtPreco.setPromptText("Preço/kg");

        TextField txtProt = new TextField();
        txtProt.setPromptText("Proteína (%)");

        TextField txtEner = new TextField();
        txtEner.setPromptText("Energia");

        TextField txtFibra = new TextField();
        txtFibra.setPromptText("Fibra (%)");

        Button btnAdicionar = new Button("Adicionar");
        btnAdicionar.setOnAction(e -> adicionarIngrediente(txtNome, txtPreco, txtProt, txtEner, txtFibra));

        HBox form = new HBox(10, txtNome, txtPreco, txtProt, txtEner, txtFibra, btnAdicionar);

        Button btnEditar = new Button("Editar selecionado");
        btnEditar.setOnAction(e -> editarIngredienteSelecionado());

        Button btnRemover = new Button("Remover selecionado");
        btnRemover.setOnAction(e -> removerIngrediente());

        HBox botoes = new HBox(10, btnEditar, btnRemover);

        VBox vbox = new VBox(10, tabelaIngredientes, form, botoes);
        vbox.setPadding(new Insets(10));

        return vbox;
    }

    private void adicionarIngrediente(TextField txtNome, TextField txtPreco,
                                      TextField txtProt, TextField txtEner, TextField txtFibra) {

        try {
            String nome = txtNome.getText().trim();
            if (nome.isEmpty()) {
                mostrarAlerta("O nome é obrigatório.");
                return;
            }

            double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
            double prot = Double.parseDouble(txtProt.getText().replace(",", "."));
            double ener = Double.parseDouble(txtEner.getText().replace(",", "."));
            double fib = Double.parseDouble(txtFibra.getText().replace(",", "."));

            ingredienteRepo.adicionar(new Ingrediente(nome, preco, prot, ener, fib));

            atualizarTabelaIngredientes();
            ingredienteRepo.guardarEmFicheiro("ingredientes.txt");

            txtNome.clear();
            txtPreco.clear();
            txtProt.clear();
            txtEner.clear();
            txtFibra.clear();

        } catch (Exception e) {
            mostrarAlerta("Erro: valores inválidos.");
        }
    }

    private void removerIngrediente() {
        Ingrediente ing = tabelaIngredientes.getSelectionModel().getSelectedItem();
        if (ing == null) {
            mostrarAlerta("Selecione um ingrediente.");
            return;
        }

        ingredienteRepo.removerPorNome(ing.getNome());
        atualizarTabelaIngredientes();

        try {
            ingredienteRepo.guardarEmFicheiro("ingredientes.txt");
        } catch (IOException ignored) {}
    }

    // =======================================================
    // EDITAR INGREDIENTE (POPUP)
    // =======================================================
    private void editarIngredienteSelecionado() {

        Ingrediente ing = tabelaIngredientes.getSelectionModel().getSelectedItem();
        if (ing == null) {
            mostrarAlerta("Selecione um ingrediente.");
            return;
        }

        Stage janela = new Stage();
        janela.setTitle("Editar: " + ing.getNome());

        TextField txtNome = new TextField(ing.getNome());
        TextField txtPreco = new TextField(String.valueOf(ing.getPrecoPorKg()));
        TextField txtProt = new TextField(String.valueOf(ing.getProteina()));
        TextField txtEner = new TextField(String.valueOf(ing.getEnergia()));
        TextField txtFibra = new TextField(String.valueOf(ing.getFibra()));

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setOnAction(e -> {
            try {
                ing.setNome(txtNome.getText());
                ing.setPrecoPorKg(Double.parseDouble(txtPreco.getText().replace(",", ".")));
                ing.setProteina(Double.parseDouble(txtProt.getText().replace(",", ".")));
                ing.setEnergia(Double.parseDouble(txtEner.getText().replace(",", ".")));
                ing.setFibra(Double.parseDouble(txtFibra.getText().replace(",", ".")));

                atualizarTabelaIngredientes();
                ingredienteRepo.guardarEmFicheiro("ingredientes.txt");
                janela.close();

            } catch (Exception ex) {
                mostrarAlerta("Erro ao guardar alterações.");
            }
        });

        VBox layout = new VBox(10,
                new Label("Nome:"), txtNome,
                new Label("Preço/kg:"), txtPreco,
                new Label("Proteína (%):"), txtProt,
                new Label("Energia:"), txtEner,
                new Label("Fibra (%):"), txtFibra,
                btnGuardar
        );
        layout.setPadding(new Insets(10));

        janela.setScene(new Scene(layout, 300, 350));
        janela.show();
    }

    private void atualizarTabelaIngredientes() {
        dadosIngredientes.setAll(ingredienteRepo.listarTodos());
    }

    // =======================================================
    // TAB 3 — ANIMAIS
    // =======================================================
    private Parent criarTabAnimais() {

        ListView<TipoAnimal> lista = new ListView<>();
        lista.getItems().addAll(tipoAnimalRepo.listarTodos());

        TextArea detalhes = new TextArea();
        detalhes.setEditable(false);

        lista.getSelectionModel().selectedItemProperty().addListener((obs, oldV, novoV) -> {
            if (novoV == null) {
                detalhes.clear();
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Exigências de ").append(novoV.getNome()).append(":\n\n");

            for (ExigenciaNutriente ex : novoV.getExigencias()) {
                sb.append("- ").append(ex.getNutriente())
                        .append(" → min=").append(ex.getMinimo())
                        .append(", max=").append(ex.getMaximo())
                        .append("\n");
            }

            detalhes.setText(sb.toString());
        });

        SplitPane split = new SplitPane(lista, detalhes);
        split.setDividerPositions(0.3);

        return split;
    }

    // =======================================================
    // CARREGAR / GUARDAR DADOS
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

    private void mostrarAlerta(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
