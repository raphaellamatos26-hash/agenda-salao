# Agenda do Salão

Sistema desktop em Java 21, JavaFX, JPA (Hibernate) e banco H2 embarcado para um salão de beleza
controlar os agendamentos das clientes e o programa de fidelidade.

Quem usa é só a responsável pelo salão. Ela faz todos os cadastros e registros. Não tem login de
cliente, pagamento online nem integração com outros sistemas.

Projeto de Extensão da disciplina Programação Orientada a Objetos II (UNIFAN, Engenharia de Software).

## Telas

| Tela | O que faz |
|---|---|
| Início | Agendamentos do dia, quantidade de clientes cadastradas, recompensas liberadas e próximos horários. Dá para concluir ou cancelar um horário do dia ali mesmo. |
| Agendamentos | Marca horário: cliente, profissional, um ou mais serviços, data e hora. Avisa se a profissional ou a cliente já tem horário nesse momento. Lista com busca por nome e filtros (hoje, próximos, anteriores, todos; por situação e por profissional). Concluir, cancelar, reabrir, editar e excluir. |
| Clientes | Cadastro com nome e telefone. Busca por nome ou telefone, filtro de quem já tem recompensa. Atalhos para agendar, ver pontos e ver histórico. |
| Fidelidade | Pontos de cada cliente com barra de progresso. Registrar 1 ponto, registrar o uso da recompensa e apagar um registro feito por engano. |
| Profissionais | Quem atende no salão (nome e especialidade). Incluir, alterar e excluir. Cada agendamento é de uma profissional. |
| Histórico | Por cliente: serviços que já fez (quantas vezes e quando), todos os agendamentos (anteriores e futuros) e todos os pontos e recompensas. |
| Serviços | Lista de serviços e preços que aparecem no agendamento. Incluir, alterar e excluir. |

O layout se ajusta ao tamanho da janela: na janela larga o menu fica na lateral e o formulário ao lado
da lista; na janela estreita o menu vira um botão no topo e as partes ficam uma embaixo da outra.

## Regra da fidelidade

- Cada serviço feito vale 1 ponto, registrado à mão pela responsável (na tela Fidelidade ou na
  pergunta que aparece quando ela conclui um agendamento).
- Com 10 pontos a recompensa é liberada (1 serviço grátis). A linha da cliente fica verde.
- Quando a cliente usa a recompensa, a responsável registra o uso e são descontados 10 pontos.
  O que sobrar continua valendo para a próxima.

## Requisitos da disciplina e onde estão

| Requisito | Onde |
|---|---|
| Encapsulamento | Atributos `private` com getters e setters em `model/*` |
| Herança e polimorfismo | `MovimentoFidelidade` (abstrata) com `PontoFidelidade` (+1) e `ResgateRecompensa` (-10). O saldo da cliente soma `getValorPontos()` de cada registro sem saber o tipo. `EntidadeBase` é a superclasse mapeada de todas as entidades. Interface `ControladorFilho` nas telas. |
| Exceções com mensagem clara | `exception/*` (`RegraNegocioException`, `ErroPersistenciaException`) e `controller/Alertas` |
| Camadas MVC com DAO | `model`, `dao`, `service`, `controller` e `view` (FXML em `src/main/resources/view`) |
| FXML, TableView, busca, filtro, validação, navegação | Todas as telas em FXML; `service/Validacao`; menu em `PrincipalController` |
| JPA: 4 ou mais entidades | `Cliente`, `Profissional`, `Servico`, `Agendamento`, `MovimentoFidelidade` (+ `PontoFidelidade` e `ResgateRecompensa`) |
| 1:N, N:N e herança mapeada | 1:N `Cliente` → `Agendamento`, `Profissional` → `Agendamento` e `Cliente` → `MovimentoFidelidade`; N:N `Agendamento` ↔ `Servico`; herança `SINGLE_TABLE` em `MovimentoFidelidade` |
| CRUD completo | Clientes, Profissionais, Agendamentos, Serviços e registros de fidelidade |
| 2 ou mais consultas JPQL com relatório | `dao/RelatorioDao`: serviços realizados por cliente (tela Histórico) e resumo do dia por situação (tela Início). Também em `AgendamentoDao` (agenda do dia, próximos horários, conflito de horário por profissional e por cliente). |
| Banco embarcado | H2 na pasta `dados` ao lado do programa |
| Executável | `gerar-executavel.bat` gera `target/agenda-salao-1.0.0.jar` |
| Cópia de segurança | `service/BackupService`: automática ao abrir e ao fechar, e botão "Fazer backup agora". Fica na pasta `backups` (guarda as 20 mais recentes). |
| LGPD | Só nome e telefone da cliente. `dados/` e `backups/` estão no `.gitignore`, então nenhum dado real vai para o repositório. |

Diagrama de classes: `docs/diagrama-de-classes.md`. Requisitos e casos de uso: `docs/requisitos.md`.
Manual do usuário: `docs/manual-do-usuario.md`.

## Como executar

Precisa do JDK 21 ou mais novo. O Maven vem junto (`mvnw.cmd`).

- Desenvolvimento: `mvnw.cmd javafx:run`
- Só o `.jar` (precisa de Java 21 instalado): `gerar-executavel.bat` e depois `iniciar.bat`
- **Para instalar no salão:** `gerar-programa.bat` cria a pasta `pacote\Agenda do Salao` com o Java
  embutido, então o computador do salão não precisa ter Java.

### Instalação no computador do salão

1. Copie a pasta `Agenda do Salao` (ou o `.zip` dela) para o computador, por exemplo em `C:\Agenda do Salao`.
2. Abra a pasta, clique com o botão direito em `Agenda do Salao.exe` e escolha
   *Enviar para > Área de trabalho (criar atalho)*.
3. Abra pelo atalho da área de trabalho.

Os dados e as cópias de segurança ficam em `C:\Users\<usuário>\AgendaSalao` (`dados` e `backups`).
Assim, se o programa for copiado de novo ou atualizado, os dados continuam lá.

Na primeira vez o sistema já cadastra alguns serviços com preço de exemplo. É só ajustar na tela Serviços.

## Restaurar uma cópia de segurança

Feche o sistema, apague o arquivo `AgendaSalao\dados\salao.mv.db`, abra o `.zip` escolhido da pasta
`AgendaSalao\backups` e coloque o `salao.mv.db` que está dentro dele na pasta `AgendaSalao\dados`.
