package com.yby.estacionamento.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.yby.estacionamento.model.Estacionamento;
import com.yby.estacionamento.model.RegistroHistorico;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class StateRepository {

    private final ObjectMapper objectMapper;
    private final Path baseDir;
    private final Path reportsDir;
    private final Path historyDir;
    private final Path stateFile;

    public StateRepository() throws IOException {
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.baseDir = Path.of(System.getProperty("user.home"), ".meu-estacionamento");
        this.reportsDir = baseDir.resolve("relatorios");
        this.historyDir = baseDir.resolve("historico-json");
        this.stateFile = baseDir.resolve("estado.json");
        Files.createDirectories(baseDir);
        Files.createDirectories(reportsDir);
        Files.createDirectories(historyDir);
    }

    public Optional<Estacionamento> loadState() {
        if (!Files.exists(stateFile)) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(stateFile.toFile(), Estacionamento.class));
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível carregar o estado local do sistema.", exception);
        }
    }

    public void saveState(Estacionamento estacionamento) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(stateFile.toFile(), estacionamento);
            archiveHistory(estacionamento.getDataOperacao(), estacionamento.getHistoricoDiario());
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível salvar o estado local do sistema.", exception);
        }
    }

    public void archiveHistory(LocalDate data, List<RegistroHistorico> historico) {
        if (data == null) {
            return;
        }
        Path file = historyDir.resolve("historico_" + data + ".json");
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), historico);
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível salvar o histórico diário em JSON.", exception);
        }
    }

    public Path buildReportPath(LocalDate data) {
        return reportsDir.resolve("historico_" + data + ".pdf");
    }

    public Path getBaseDir() {
        return baseDir;
    }
}
