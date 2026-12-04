# Diagrama de classes (modelo e persistência)

```mermaid
classDiagram
    class EntidadeBase {
        <<MappedSuperclass>>
        -Long id
    }
    class Cliente {
        -String nome
        -String telefone
        +getPontos() int
        +getPontosGanhos() int
        +getRecompensasUsadas() int
        +temRecompensaDisponivel() boolean
        +getSituacaoFidelidade() String
    }
    class Profissional {
        -String nome
        -String especialidade
    }
    class Servico {
        -String nome
        -BigDecimal preco
    }
    class Agendamento {
        -LocalDateTime dataHora
        -StatusAgendamento status
        -String observacao
        +concluir()
        +cancelar()
        +reabrir()
        +getValorTotal() BigDecimal
    }
    class StatusAgendamento {
        <<enumeration>>
        AGENDADO
        CONCLUIDO
        CANCELADO
    }
    class MovimentoFidelidade {
        <<abstract>>
        -LocalDateTime dataHora
        -String descricao
        +getValorPontos()* int
        +getTipo()* String
    }
    class PontoFidelidade {
        +getValorPontos() 1
    }
    class ResgateRecompensa {
        +getValorPontos() -10
    }

    EntidadeBase <|-- Cliente
    EntidadeBase <|-- Profissional
    EntidadeBase <|-- Servico
    EntidadeBase <|-- Agendamento
    EntidadeBase <|-- MovimentoFidelidade
    MovimentoFidelidade <|-- PontoFidelidade
    MovimentoFidelidade <|-- ResgateRecompensa
    Cliente "1" --> "0..*" Agendamento : marca
    Cliente "1" --> "0..*" MovimentoFidelidade : acumula
    Profissional "1" --> "0..*" Agendamento : atende
    Agendamento "0..*" --> "1..*" Servico : inclui
    Agendamento --> StatusAgendamento
```

## Tabelas geradas pelo JPA

| Tabela | Origem |
|---|---|
| `cliente` | `Cliente` |
| `profissional` | `Profissional` |
| `servico` | `Servico` |
| `agendamento` | `Agendamento` (chaves estrangeiras `cliente_id` e `profissional_id`) |
| `agendamento_servico` | relacionamento N:N entre `Agendamento` e `Servico` |
| `movimento_fidelidade` | `PontoFidelidade` e `ResgateRecompensa` na mesma tabela, separados pela coluna `tipo` (`PONTO` ou `RESGATE`) |

## Camadas

`model` → `dao` (JPA e JPQL) → `service` (regras e validações) → `controller` (JavaFX) → `view` (FXML).
