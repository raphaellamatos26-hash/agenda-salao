# Requisitos e casos de uso

## Contexto

O salão controla os horários e a fidelidade das clientes em caderno. Isso dificulta saber quem está
marcado no dia, quantos pontos cada cliente tem e quando ela ganhou o serviço grátis.

Usuária do sistema: a responsável pelo salão (única usuária). Ela faz todos os registros.

## Requisitos funcionais

| Código | Requisito |
|---|---|
| RF01 | Mostrar na tela inicial os agendamentos do dia, a quantidade de clientes cadastradas e os próximos horários. |
| RF02 | Cadastrar, editar, excluir e buscar clientes (nome e telefone). |
| RF03 | Consultar o histórico de serviços realizados por cliente. |
| RF04 | Registrar agendamento com cliente, profissional, um ou mais serviços, data e horário. |
| RF05 | Marcar o agendamento como concluído ou cancelado (e reabrir, se marcou errado). |
| RF06 | Avisar quando a profissional já tiver outra cliente no mesmo dia e horário, ou a cliente já estiver marcada com outra profissional. |
| RF07 | Registrar manualmente 1 ponto de fidelidade por serviço realizado. |
| RF08 | Mostrar quantos pontos cada cliente acumulou e quanto falta para a recompensa. |
| RF09 | Liberar a recompensa ao completar 10 pontos. |
| RF10 | Registrar quando a recompensa for usada (desconta 10 pontos). |
| RF11 | Consultar agendamentos anteriores e futuros de cada cliente. |
| RF12 | Cadastrar, editar e excluir os serviços e preços. |
| RF13 | Fazer cópia de segurança dos dados. |
| RF14 | Cadastrar, editar e excluir as profissionais que atendem no salão e filtrar a agenda por profissional. |

## Requisitos não funcionais

| Código | Requisito |
|---|---|
| RNF01 | Funcionar sem internet, em computador simples, com banco embarcado (H2). |
| RNF02 | Interface simples, com letras legíveis, botões grandes e mensagens claras. |
| RNF03 | Layout que se ajusta a janelas largas (computador) e estreitas (tamanho de celular). |
| RNF04 | Guardar só nome e telefone da cliente (LGPD). |
| RNF05 | Cópia de segurança automática ao abrir e ao fechar. |

## Regras de negócio

| Código | Regra |
|---|---|
| RN01 | Nome e telefone são obrigatórios. O telefone precisa ter DDD e não pode repetir. |
| RN02 | Agendamento novo não pode ter data no passado. Precisa de pelo menos um serviço. |
| RN03 | Agendamento cancelado não pode ser concluído sem antes ser reaberto. Concluído não pode ser cancelado. |
| RN04 | Cada ponto vale 1. Com 10 pontos a cliente tem direito a 1 serviço grátis. |
| RN05 | Só é possível registrar o uso da recompensa com 10 pontos ou mais. |
| RN06 | Não é possível apagar um ponto que já foi usado numa recompensa (o saldo não fica negativo). |
| RN07 | Serviço que já está em algum agendamento não pode ser excluído, só alterado. |
| RN08 | Ao excluir uma cliente, os agendamentos e pontos dela também são excluídos (com confirmação). |
| RN09 | Todo agendamento novo precisa de uma profissional. Profissional com agendamentos não pode ser excluída. |

## Casos de uso

**UC01 Marcar horário**
1. A responsável abre Agendamentos (ou clica em "Novo agendamento" no Início).
2. Escolhe ou digita o nome da cliente. Se for nova, o sistema pede o telefone e cadastra.
3. Escolhe a profissional, marca os serviços, escolhe data e horário e salva.
4. Se a profissional já tiver alguém no mesmo horário, ou a cliente já estiver marcada com outra profissional, o sistema avisa e pergunta se quer marcar mesmo assim.

**UC02 Concluir atendimento e dar ponto**
1. Na agenda do dia, a responsável seleciona o horário e clica em "Concluir".
2. O sistema pergunta se quer registrar 1 ponto de fidelidade para a cliente.
3. Se sim, registra e mostra o saldo. Se chegou a 10, avisa que a recompensa foi liberada.

**UC03 Usar recompensa**
1. Na tela Fidelidade, a responsável seleciona a cliente (linha verde).
2. Informa o serviço que foi feito de graça (opcional) e clica em "Usar recompensa".
3. O sistema confirma e desconta 10 pontos.

**UC04 Consultar histórico**
1. Na tela Histórico (ou pelo atalho na tela Clientes), escolhe a cliente.
2. O sistema mostra pontos atuais, serviços realizados, agendamentos e registros de pontos.

**UC05 Cancelar horário**
1. A responsável seleciona o agendamento e clica em "Cancelar horário".
2. O sistema pede confirmação e marca como cancelado.

**UC06 Manter clientes, profissionais e serviços**
Incluir, alterar, excluir e buscar nas telas Clientes, Profissionais e Serviços.
