# Manual do usuário: Agenda do Salão

## Abrindo o sistema

Dê dois cliques no ícone **Agenda do Salao** na área de trabalho. A primeira tela é o **Início**.

O menu fica na lateral esquerda. Se a janela estiver pequena, o menu aparece no botão **Menu** no topo.

## Início

Mostra como está o dia:

- **Agendamentos hoje**: quantos horários tem hoje e quantos já foram feitos ou cancelados.
- **Clientes cadastradas**: total de clientes.
- **Recompensas liberadas**: quantas clientes já têm 10 pontos.
- **Próximo horário**: o próximo atendimento marcado.

Na **Agenda de hoje**, clique em um horário e use **Concluir** quando a cliente for atendida ou
**Cancelar horário** se ela desmarcou.

## Marcar um horário

1. Clique em **Agendamentos** no menu.
2. Em **Cliente**, comece a digitar o nome ou clique na setinha para escolher.
   Se for uma cliente nova, digite o nome completo e, ao salvar, o sistema pede o telefone.
3. Em **Profissional**, escolha quem vai atender.
4. Marque os serviços (pode marcar mais de um).
5. Escolha a data e o horário. O horário também pode ser digitado, por exemplo `14:30`.
6. Clique em **Salvar agendamento**.

Cada profissional tem a sua agenda. O sistema avisa se a profissional escolhida já tem outra cliente
nesse horário, ou se a cliente já está marcada com outra profissional.

Para mudar um horário, clique nele na lista, altere o que precisar e salve de novo.
Use **Limpar** para voltar a um agendamento novo.

Os filtros em cima da lista mostram os horários de hoje, os próximos, os anteriores ou todos,
e também só os horários de uma profissional.

## Quando a cliente for atendida

Selecione o horário e clique em **Concluir**. O sistema pergunta se quer registrar 1 ponto de
fidelidade. Clique em **Sim** para registrar.

Marcou errado? Selecione e clique em **Reabrir**.

## Programa de fidelidade

Cada serviço vale 1 ponto. Com **10 pontos** a cliente ganha **1 serviço grátis**.

Na tela **Fidelidade**:

- Clique na cliente para ver os pontos e a barra de progresso.
- **+1 Registrar ponto**: dá 1 ponto. Pode escrever qual serviço foi feito (não é obrigatório).
- Quando a cliente tem 10 pontos ou mais, a linha dela fica **verde** e o botão
  **Usar recompensa** é liberado. Ao usar, o sistema desconta 10 pontos.
- Lançou um ponto errado? Clique no registro em **Registros da cliente** e depois em
  **Apagar registro selecionado**.

## Clientes

Na tela **Clientes** você cadastra, altera e exclui clientes.

- Para cadastrar: preencha nome e telefone e clique em **Salvar**.
- Para alterar: clique na cliente na lista, mude os dados e clique em **Salvar**.
- Para excluir: clique na cliente e em **Excluir**. Atenção: os horários e pontos dela também são apagados.
- A busca funciona pelo nome ou pelo telefone.
- Os atalhos **Agendar horário**, **Pontos** e **Ver histórico** levam direto para a cliente escolhida.

## Histórico

Escolha a cliente e veja:

- pontos atuais, quantos serviços já fez e quantas recompensas usou;
- os serviços que já fez e quando foi a última vez;
- todos os agendamentos, anteriores e futuros;
- todos os pontos ganhos e recompensas usadas.

## Profissionais

Lista de quem atende no salão, com nome e especialidade. Elas aparecem no campo **Profissional**
na hora de agendar. Quem já tem horários marcados não pode ser excluída.

## Serviços

Lista de serviços e preços que aparecem na hora de agendar. Clique em um serviço para mudar o nome
ou o preço. Um serviço que já foi usado em algum agendamento não pode ser excluído.

## Cópia de segurança

O sistema faz uma cópia sozinho toda vez que abre e fecha. Também dá para fazer na hora pelo botão
**Fazer backup agora**. As cópias ficam na pasta `AgendaSalao\backups`, dentro da pasta do seu usuário no computador. É bom copiar essa pasta para um pen drive
de vez em quando.

## Mensagens de aviso

Se faltar alguma informação ou algo estiver errado (telefone sem DDD, data que já passou, nenhum
serviço marcado), o sistema mostra uma mensagem dizendo o que corrigir. Nada é salvo até estar certo.
