package com.yby.estacionamento.controller;

import com.yby.estacionamento.config.AppProperties;
import com.yby.estacionamento.model.ResumoOcupacao;
import com.yby.estacionamento.model.Vaga;
import com.yby.estacionamento.service.EstacionamentoService;
import com.yby.estacionamento.util.DateTimeUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Optional;

@Component
public class MainController {

    private final EstacionamentoService estacionamentoService;
    private final AppProperties appProperties;
    private final GridPane vagasGrid = new GridPane();
    private final Label totalLabel = new Label();
    private final Label livresLabel = new Label();
    private final Label ocupadasLabel = new Label();
    private final Label rodapeLabel = new Label();
    private Integer vagaSelecionada;

    public MainController(EstacionamentoService estacionamentoService, AppProperties appProperties) {
        this.estacionamentoService = estacionamentoService;
        this.appProperties = appProperties;
    }

    public Scene createScene(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(24));

        VBox top = new VBox(6);
        Label title = new Label(appProperties.getAppName());
        title.getStyleClass().add("title-label");
        Label subtitle = new Label(appProperties.getOrganization() + "  •  Sistema desktop offline");
        subtitle.getStyleClass().add("subtitle-label");

        HBox counters = new HBox(12, totalLabel, livresLabel, ocupadasLabel);
        totalLabel.getStyleClass().add("counter-label");
        livresLabel.getStyleClass().add("counter-label");
        ocupadasLabel.getStyleClass().add("counter-label");
        counters.setPadding(new Insets(12, 0, 8, 0));
        top.getChildren().addAll(title, subtitle, counters);

        vagasGrid.setHgap(12);
        vagasGrid.setVgap(12);

        VBox gridWrapper = new VBox(vagasGrid);
        gridWrapper.getStyleClass().add("grid-wrapper");
        ScrollPane scrollPane = new ScrollPane(gridWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        Button adicionarBtn = new Button("Adicionar");
        adicionarBtn.getStyleClass().add("action-button");
        adicionarBtn.setOnAction(event -> abrirDialogoEntrada());

        Button removerBtn = new Button("Remover");
        removerBtn.getStyleClass().add("secondary-button");
        removerBtn.setOnAction(event -> removerSelecionada());

        Button relatorioBtn = new Button("Relatório");
        relatorioBtn.getStyleClass().add("secondary-button");
        relatorioBtn.setOnAction(event -> gerarRelatorio());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        rodapeLabel.getStyleClass().add("subtitle-label");
        HBox bottom = new HBox(10, adicionarBtn, removerBtn, relatorioBtn, spacer, rodapeLabel);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.setPadding(new Insets(18, 0, 0, 0));

        root.setTop(top);
        root.setCenter(scrollPane);
        root.setBottom(bottom);

        Scene scene = new Scene(root, 1200, 760);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        atualizarTela();
        return scene;
    }

    private void atualizarTela() {
        vagasGrid.getChildren().clear();
        ResumoOcupacao resumo = estacionamentoService.getResumo();
        totalLabel.setText("Total de vagas: " + resumo.getTotal());
        livresLabel.setText("Vagas livres: " + resumo.getLivres());
        ocupadasLabel.setText("Ocupadas: " + resumo.getOcupadas());
        rodapeLabel.setText("Dados salvos em: " + estacionamentoService.getDiretorioDados());

        int columns = 5;
        int index = 0;
        for (Vaga vaga : estacionamentoService.getEstadoAtual().getVagas()) {
            VBox card = criarCardVaga(vaga);
            vagasGrid.add(card, index % columns, index / columns);
            index++;
        }
    }

    private VBox criarCardVaga(Vaga vaga) {
        Label title = new Label("Vaga " + vaga.getNumero());
        title.getStyleClass().add("slot-title");

        String status = vaga.isOcupada() ? "Ocupada" : "Livre";
        Label statusLabel = new Label("Status: " + status);
        statusLabel.getStyleClass().add("slot-text");

        String placa = vaga.getVeiculoAtual() != null ? vaga.getVeiculoAtual().getPlaca() : "-";
        String modelo = vaga.getVeiculoAtual() != null ? vaga.getVeiculoAtual().getModelo() : "-";
        String entrada = vaga.getVeiculoAtual() != null ? DateTimeUtils.format(vaga.getVeiculoAtual().getDataHoraEntrada()) : "-";

        Label placaLabel = new Label("Placa: " + placa);
        Label modeloLabel = new Label("Modelo: " + (modelo == null || modelo.isBlank() ? "-" : modelo));
        Label entradaLabel = new Label("Entrada: " + entrada);
        placaLabel.getStyleClass().add("slot-text");
        modeloLabel.getStyleClass().add("slot-text");
        entradaLabel.getStyleClass().add("slot-text");

        VBox card = new VBox(6, title, statusLabel, placaLabel, modeloLabel, entradaLabel);
        card.setPrefWidth(190);
        card.setMinHeight(130);
        card.getStyleClass().add("slot-card");
        card.getStyleClass().add(vaga.isOcupada() ? "slot-card-occupied" : "slot-card-free");
        if (vagaSelecionada != null && vagaSelecionada == vaga.getNumero()) {
            card.getStyleClass().add("slot-card-selected");
        }
        card.setOnMouseClicked(event -> {
            vagaSelecionada = vaga.getNumero();
            atualizarTela();
        });
        return card;
    }

    private void abrirDialogoEntrada() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Adicionar veículo");
        dialog.setHeaderText("Informe os dados do veículo");

        TextField placaField = new TextField();
        placaField.setPromptText("Placa");
        TextField modeloField = new TextField();
        modeloField.setPromptText("Modelo");
        TextField corField = new TextField();
        corField.setPromptText("Cor");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Placa"), placaField);
        form.addRow(1, new Label("Modelo"), modeloField);
        form.addRow(2, new Label("Cor"), corField);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Vaga vaga = estacionamentoService.registrarEntrada(placaField.getText(), modeloField.getText(), corField.getText());
                vagaSelecionada = vaga.getNumero();
                atualizarTela();
                showInfo("Entrada registrada", "Veículo alocado na vaga " + vaga.getNumero() + ".");
            } catch (Exception exception) {
                showError("Falha ao registrar entrada", exception.getMessage());
            }
        }
    }

    private void removerSelecionada() {
        if (vagaSelecionada == null) {
            showError("Seleção obrigatória", "Selecione uma vaga ocupada para registrar a saída.");
            return;
        }
        try {
            estacionamentoService.registrarSaida(vagaSelecionada);
            atualizarTela();
            showInfo("Saída registrada", "A vaga " + vagaSelecionada + " foi liberada com sucesso.");
            vagaSelecionada = null;
        } catch (Exception exception) {
            showError("Falha ao registrar saída", exception.getMessage());
        }
    }

    private void gerarRelatorio() {
        try {
            Path pdf = estacionamentoService.gerarRelatorioDiario();
            showInfo("Relatório gerado", "PDF salvo em:\n" + pdf);
        } catch (Exception exception) {
            showError("Falha ao gerar relatório", exception.getMessage());
        }
    }

    public void onClose() {
        // Estado já é persistido a cada operação.
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
