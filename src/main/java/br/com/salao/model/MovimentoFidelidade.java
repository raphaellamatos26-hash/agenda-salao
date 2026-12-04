package br.com.salao.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Registro do programa de fidelidade feito pela responsável do salão.
 * Herança mapeada em uma única tabela (SINGLE_TABLE):
 * {@link PontoFidelidade} soma 1 ponto e {@link ResgateRecompensa} desconta 10.
 * O saldo da cliente é calculado por polimorfismo em {@link #getValorPontos()}.
 */
@Entity
@Table(name = "movimento_fidelidade")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", length = 10)
public abstract class MovimentoFidelidade extends EntidadeBase {
    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(length = 120)
    private String descricao;

    protected MovimentoFidelidade() { }

    protected MovimentoFidelidade(Cliente cliente, String descricao) {
        this.cliente = Objects.requireNonNull(cliente);
        this.dataHora = LocalDateTime.now();
        this.descricao = descricao;
    }

    public Cliente getCliente() { return cliente; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getDescricao() { return descricao; }

    /** Quanto este registro soma (ou desconta) no saldo de pontos. */
    public abstract int getValorPontos();

    /** Nome do tipo de registro, mostrado nas telas. */
    public abstract String getTipo();
}
