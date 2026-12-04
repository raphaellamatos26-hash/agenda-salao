package br.com.salao.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Recompensa usada pela cliente: desconta os 10 pontos do saldo. */
@Entity
@DiscriminatorValue("RESGATE")
public class ResgateRecompensa extends MovimentoFidelidade {
    protected ResgateRecompensa() { }

    public ResgateRecompensa(Cliente cliente, String descricao) { super(cliente, descricao); }

    @Override public int getValorPontos() { return -Cliente.PONTOS_PARA_RECOMPENSA; }

    @Override public String getTipo() { return "Recompensa usada"; }
}
