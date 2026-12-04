package br.com.salao.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Cliente do salão: nome e telefone (só o necessário, conforme a LGPD).
 * Tem vários agendamentos (1:N) e vários registros de fidelidade (1:N).
 *
 * Programa de fidelidade: cada serviço feito vale 1 ponto, registrado à mão pela responsável.
 * Com 10 pontos a cliente ganha uma recompensa; ao usar, são descontados 10 pontos.
 */
@Entity
@Table(name = "cliente")
public class Cliente extends EntidadeBase {
    public static final int PONTOS_PARA_RECOMPENSA = 10;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(nullable = false, length = 20, unique = true)
    private String telefone;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Agendamento> agendamentos = new ArrayList<>();

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("dataHora DESC")
    private List<MovimentoFidelidade> movimentos = new ArrayList<>();

    protected Cliente() { }

    public Cliente(String nome, String telefone) {
        this.nome = Objects.requireNonNull(nome);
        this.telefone = Objects.requireNonNull(telefone);
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = Objects.requireNonNull(nome); }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = Objects.requireNonNull(telefone); }

    public List<MovimentoFidelidade> getMovimentos() { return Collections.unmodifiableList(movimentos); }
    public void adicionarMovimento(MovimentoFidelidade movimento) { movimentos.add(0, movimento); }
    public void removerMovimento(MovimentoFidelidade movimento) { movimentos.remove(movimento); }

    /**
     * Saldo de pontos: soma o valor de cada registro (polimorfismo).
     * Um ponto vale +1 e uma recompensa usada vale -10.
     */
    public int getPontos() {
        return movimentos.stream().mapToInt(MovimentoFidelidade::getValorPontos).sum();
    }

    /** Total de pontos já ganhos, sem descontar as recompensas usadas. */
    public int getPontosGanhos() {
        return (int) movimentos.stream().filter(m -> m.getValorPontos() > 0).count();
    }

    public int getRecompensasUsadas() {
        return (int) movimentos.stream().filter(m -> m instanceof ResgateRecompensa).count();
    }

    public boolean temRecompensaDisponivel() { return getPontos() >= PONTOS_PARA_RECOMPENSA; }

    public int getRecompensasDisponiveis() { return getPontos() / PONTOS_PARA_RECOMPENSA; }

    public int pontosQueFaltam() {
        return PONTOS_PARA_RECOMPENSA - (getPontos() % PONTOS_PARA_RECOMPENSA);
    }

    public String getSituacaoFidelidade() {
        int disponiveis = getRecompensasDisponiveis();
        if (disponiveis == 1) return "Recompensa liberada!";
        if (disponiveis > 1) return disponiveis + " recompensas liberadas!";
        int faltam = pontosQueFaltam();
        return faltam == 1 ? "Falta 1 ponto" : "Faltam " + faltam + " pontos";
    }

    @Override
    public String toString() { return nome; }
}
