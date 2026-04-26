package com.yby.estacionamento.model;

public class ResumoOcupacao {
    private final int total;
    private final int ocupadas;
    private final int livres;

    public ResumoOcupacao(int total, int ocupadas) {
        this.total = total;
        this.ocupadas = ocupadas;
        this.livres = total - ocupadas;
    }

    public int getTotal() {
        return total;
    }

    public int getOcupadas() {
        return ocupadas;
    }

    public int getLivres() {
        return livres;
    }
}
