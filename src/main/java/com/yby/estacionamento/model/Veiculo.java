package com.yby.estacionamento.model;

import java.time.LocalDateTime;

public class Veiculo {
    private String placa;
    private String cor;
    private String modelo;
    private LocalDateTime dataHoraEntrada;
    private LocalDateTime dataHoraSaida;

    public Veiculo() {
    }

    public Veiculo(String placa, String cor, String modelo, LocalDateTime dataHoraEntrada) {
        this.placa = placa;
        this.cor = cor;
        this.modelo = modelo;
        this.dataHoraEntrada = dataHoraEntrada;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public LocalDateTime getDataHoraEntrada() {
        return dataHoraEntrada;
    }

    public void setDataHoraEntrada(LocalDateTime dataHoraEntrada) {
        this.dataHoraEntrada = dataHoraEntrada;
    }

    public LocalDateTime getDataHoraSaida() {
        return dataHoraSaida;
    }

    public void setDataHoraSaida(LocalDateTime dataHoraSaida) {
        this.dataHoraSaida = dataHoraSaida;
    }
}
