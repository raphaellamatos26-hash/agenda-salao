package br.com.salao.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Pessoa que atende no salão (cabeleireira, manicure, designer de sobrancelha...). */
@Entity
@Table(name = "profissional")
public class Profissional extends EntidadeBase {
    @Column(nullable = false, length = 80, unique = true)
    private String nome;

    @Column(length = 60)
    private String especialidade;

    protected Profissional() { }

    public Profissional(String nome, String especialidade) {
        this.nome = nome;
        this.especialidade = especialidade;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) { this.especialidade = especialidade; }

    @Override
    public String toString() { return nome; }
}
