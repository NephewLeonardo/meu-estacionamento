package com.yby.estacionamento.model;

import java.time.LocalDateTime;

public class RegistroHistorico {
    private String placa;
    private String modelo;
    private String cor;
    private LocalDateTime entrada;
    private LocalDateTime saida;

    public RegistroHistorico() {
    }

    public RegistroHistorico(String placa, String modelo, String cor, LocalDateTime entrada, LocalDateTime saida) {
        this.placa = placa;
        this.modelo = modelo;
        this.cor = cor;
        this.entrada = entrada;
        this.saida = saida;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public void setEntrada(LocalDateTime entrada) {
        this.entrada = entrada;
    }

    public LocalDateTime getSaida() {
        return saida;
    }

    public void setSaida(LocalDateTime saida) {
        this.saida = saida;
    }
}
