package br.com.salao.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Um ponto ganho por um serviço realizado. */
@Entity
@DiscriminatorValue("PONTO")
public class PontoFidelidade extends MovimentoFidelidade {
    protected PontoFidelidade() { }

    public PontoFidelidade(Cliente cliente, String descricao) { super(cliente, descricao); }

    @Override public int getValorPontos() { return 1; }

    @Override public String getTipo() { return "Ponto ganho"; }
}
