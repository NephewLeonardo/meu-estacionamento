package com.yby.estacionamento.service;

import com.yby.estacionamento.config.AppProperties;
import com.yby.estacionamento.model.Estacionamento;
import com.yby.estacionamento.model.RegistroHistorico;
import com.yby.estacionamento.model.ResumoOcupacao;
import com.yby.estacionamento.model.Vaga;
import com.yby.estacionamento.model.Veiculo;
import com.yby.estacionamento.repository.StateRepository;
import com.yby.estacionamento.util.PdfGeneratorUtil;
import com.yby.estacionamento.util.PlacaUtils;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class EstacionamentoService {

    private static final int MAX_VAGAS = 50;

    private final StateRepository repository;
    private final PdfGeneratorUtil pdfGeneratorUtil;
    private final AppProperties appProperties;
    private Estacionamento estacionamento;

    public EstacionamentoService(StateRepository repository,
                                 PdfGeneratorUtil pdfGeneratorUtil,
                                 AppProperties appProperties) {
        this.repository = repository;
        this.pdfGeneratorUtil = pdfGeneratorUtil;
        this.appProperties = appProperties;
        this.estacionamento = repository.loadState().orElseGet(this::novoEstacionamento);
        sincronizarViradaDoDia();
        repository.saveState(estacionamento);
    }

    public synchronized Estacionamento getEstadoAtual() {
        sincronizarViradaDoDia();
        return estacionamento;
    }

    public synchronized ResumoOcupacao getResumo() {
        long ocupadas = estacionamento.getVagas().stream().filter(Vaga::isOcupada).count();
        return new ResumoOcupacao(estacionamento.getVagas().size(), (int) ocupadas);
    }

    public synchronized Vaga registrarEntrada(String placa, String modelo, String cor) {
        sincronizarViradaDoDia();
        if (!PlacaUtils.valida(placa)) {
            throw new IllegalArgumentException("Informe uma placa válida.");
        }
        String placaNormalizada = PlacaUtils.normalizar(placa);
        boolean placaAtiva = estacionamento.getVagas().stream()
                .filter(Vaga::isOcupada)
                .map(Vaga::getVeiculoAtual)
                .anyMatch(veiculo -> PlacaUtils.normalizar(veiculo.getPlaca()).equals(placaNormalizada));
        if (placaAtiva) {
            throw new IllegalArgumentException("Já existe um veículo ativo com essa placa.");
        }

        Vaga vagaLivre = estacionamento.getVagas().stream()
                .filter(vaga -> !vaga.isOcupada())
                .min(Comparator.comparingInt(Vaga::getNumero))
                .orElseThrow(() -> new IllegalStateException("Não há vagas livres disponíveis."));

        Veiculo veiculo = new Veiculo(placaNormalizada, cor == null ? "" : cor.trim(), modelo == null ? "" : modelo.trim(), LocalDateTime.now());
        vagaLivre.setOcupada(true);
        vagaLivre.setVeiculoAtual(veiculo);
        repository.saveState(estacionamento);
        return vagaLivre;
    }

    public synchronized RegistroHistorico registrarSaida(int numeroVaga) {
        sincronizarViradaDoDia();
        Vaga vaga = estacionamento.getVagas().stream()
                .filter(item -> item.getNumero() == numeroVaga)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Vaga não encontrada."));

        if (!vaga.isOcupada() || vaga.getVeiculoAtual() == null) {
            throw new IllegalStateException("Não é possível remover uma vaga vazia.");
        }

        Veiculo veiculo = vaga.getVeiculoAtual();
        veiculo.setDataHoraSaida(LocalDateTime.now());
        RegistroHistorico historico = new RegistroHistorico(
                veiculo.getPlaca(),
                veiculo.getModelo(),
                veiculo.getCor(),
                veiculo.getDataHoraEntrada(),
                veiculo.getDataHoraSaida()
        );

        estacionamento.getHistoricoDiario().add(historico);
        vaga.setOcupada(false);
        vaga.setVeiculoAtual(null);
        repository.saveState(estacionamento);
        return historico;
    }

    public synchronized Path gerarRelatorioDiario() {
        sincronizarViradaDoDia();
        Path destino = repository.buildReportPath(estacionamento.getDataOperacao());
        Path pdf = pdfGeneratorUtil.gerarRelatorio(estacionamento.getDataOperacao(), estacionamento.getHistoricoDiario(), destino);
        repository.saveState(estacionamento);
        return pdf;
    }

    public synchronized Path encerrarDia() {
        sincronizarViradaDoDia();
        fecharVeiculosAtivosNoFimDoDia(estacionamento.getDataOperacao().atTime(LocalTime.of(23, 59, 59)));
        Path pdf = pdfGeneratorUtil.gerarRelatorio(estacionamento.getDataOperacao(), estacionamento.getHistoricoDiario(), repository.buildReportPath(estacionamento.getDataOperacao()));
        estacionamento = novoEstacionamento();
        repository.saveState(estacionamento);
        return pdf;
    }

    public Path getDiretorioDados() {
        return repository.getBaseDir();
    }

    private void sincronizarViradaDoDia() {
        LocalDate hoje = LocalDate.now();
        if (estacionamento.getDataOperacao() == null) {
            estacionamento.setDataOperacao(hoje);
        }
        if (!estacionamento.getDataOperacao().isEqual(hoje)) {
            LocalDate dataAnterior = estacionamento.getDataOperacao();
            fecharVeiculosAtivosNoFimDoDia(dataAnterior.atTime(LocalTime.of(23, 59, 59)));
            pdfGeneratorUtil.gerarRelatorio(dataAnterior, estacionamento.getHistoricoDiario(), repository.buildReportPath(dataAnterior));
            estacionamento = novoEstacionamento();
            repository.saveState(estacionamento);
        }
    }

    private void fecharVeiculosAtivosNoFimDoDia(LocalDateTime horarioSaida) {
        List<RegistroHistorico> pendencias = new ArrayList<>();
        for (Vaga vaga : estacionamento.getVagas()) {
            if (vaga.isOcupada() && vaga.getVeiculoAtual() != null) {
                Veiculo veiculo = vaga.getVeiculoAtual();
                veiculo.setDataHoraSaida(horarioSaida);
                pendencias.add(new RegistroHistorico(
                        veiculo.getPlaca(),
                        veiculo.getModelo(),
                        veiculo.getCor(),
                        veiculo.getDataHoraEntrada(),
                        veiculo.getDataHoraSaida()
                ));
                vaga.setOcupada(false);
                vaga.setVeiculoAtual(null);
            }
        }
        estacionamento.getHistoricoDiario().addAll(pendencias);
    }

    private Estacionamento novoEstacionamento() {
        int capacidade = appProperties.getParkingCapacity();
        if (capacidade < 1 || capacidade > MAX_VAGAS) {
            throw new IllegalArgumentException("A capacidade deve estar entre 1 e 50 vagas.");
        }
        Estacionamento novo = new Estacionamento();
        novo.setDataOperacao(LocalDate.now());
        List<Vaga> vagas = new ArrayList<>();
        for (int i = 1; i <= capacidade; i++) {
            vagas.add(new Vaga(i));
        }
        novo.setVagas(vagas);
        novo.setHistoricoDiario(new ArrayList<>());
        return novo;
    }
}
