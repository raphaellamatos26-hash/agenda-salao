package br.com.salao.model;

import br.com.salao.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Horário marcado para uma cliente (N:1), com uma profissional (N:1) e um ou mais serviços (N:N).
 * Começa como AGENDADO e depois é marcado como CONCLUÍDO ou CANCELADO.
 */
@Entity
@Table(name = "agendamento")
public class Agendamento extends EntidadeBase {
    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    /** Quem vai atender. Pode ficar vazio só em agendamentos antigos, de antes desse cadastro. */
    @ManyToOne
    @JoinColumn(name = "profissional_id")
    private Profissional profissional;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "agendamento_servico",
            joinColumns = @JoinColumn(name = "agendamento_id"),
            inverseJoinColumns = @JoinColumn(name = "servico_id"))
    private Set<Servico> servicos = new LinkedHashSet<>();

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private StatusAgendamento status = StatusAgendamento.AGENDADO;

    @Column(length = 200)
    private String observacao;

    protected Agendamento() { }

    public Agendamento(Cliente cliente, Profissional profissional, LocalDateTime dataHora,
                       Collection<Servico> servicos, String observacao) {
        this.cliente = Objects.requireNonNull(cliente);
        this.profissional = Objects.requireNonNull(profissional);
        this.dataHora = Objects.requireNonNull(dataHora);
        this.servicos.addAll(servicos);
        this.observacao = observacao;
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = Objects.requireNonNull(cliente); }
    public Profissional getProfissional() { return profissional; }
    public void setProfissional(Profissional profissional) { this.profissional = Objects.requireNonNull(profissional); }
    public String getNomeProfissional() { return profissional == null ? "Não definida" : profissional.getNome(); }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = Objects.requireNonNull(dataHora); }
    public Set<Servico> getServicos() { return servicos; }
    public StatusAgendamento getStatus() { return status; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public void substituirServicos(Collection<Servico> novos) {
        servicos.clear();
        servicos.addAll(novos);
    }

    public boolean isAberto() { return status == StatusAgendamento.AGENDADO; }

    public void concluir() {
        if (status == StatusAgendamento.CANCELADO)
            throw new RegraNegocioException("Este agendamento foi cancelado. Reabra antes de concluir.");
        status = StatusAgendamento.CONCLUIDO;
    }

    public void cancelar() {
        if (status == StatusAgendamento.CONCLUIDO)
            throw new RegraNegocioException("Este agendamento já foi concluído e não pode ser cancelado.");
        status = StatusAgendamento.CANCELADO;
    }

    /** Volta para "Agendado" (para corrigir um clique errado). */
    public void reabrir() { status = StatusAgendamento.AGENDADO; }

    public BigDecimal getValorTotal() {
        return servicos.stream().map(Servico::getPreco).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getDescricaoServicos() {
        return servicos.stream().map(Servico::getNome).sorted().collect(Collectors.joining(", "));
    }
}
