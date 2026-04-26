package com.yby.estacionamento.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Estacionamento {
    private LocalDate dataOperacao;
    private List<Vaga> vagas = new ArrayList<>();
    private List<RegistroHistorico> historicoDiario = new ArrayList<>();

    public LocalDate getDataOperacao() {
        return dataOperacao;
    }

    public void setDataOperacao(LocalDate dataOperacao) {
        this.dataOperacao = dataOperacao;
    }

    public List<Vaga> getVagas() {
        return vagas;
    }

    public void setVagas(List<Vaga> vagas) {
        this.vagas = vagas;
    }

    public List<RegistroHistorico> getHistoricoDiario() {
        return historicoDiario;
    }

    public void setHistoricoDiario(List<RegistroHistorico> historicoDiario) {
        this.historicoDiario = historicoDiario;
    }
}
