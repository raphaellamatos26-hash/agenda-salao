# Relatório de Atividade de Extensão (rascunho)

> Rascunho para passar para o modelo da coordenação. Tudo que está entre colchetes precisa ser
> preenchido com os dados reais da equipe e do salão. Apague esta observação antes de entregar.

## Identificação

- **Título:** Software para a Comunidade: sistemas desktop em Java para organizações locais
- **Instituto:** UNIFAN
- **Curso:** Engenharia de Software
- **Disciplina:** Programação Orientada a Objetos II (4º período)
- **Responsável:** Prof. Daniel Corrêa da Silva
- **Liga Acadêmica:** Não
- **Áreas de conhecimento:** Ciências Exatas e da Terra; Engenharia/Tecnologia
- **Áreas temáticas:** Tecnologia e produção; Educação
- **Caracterização:** Projeto, com prestação de serviço (software entregue ao parceiro)
- **Período:** 23/11/2026 a 04/12/2026, 40 horas

## Objetivo(s)

**Geral:** desenvolver e entregar ao [nome do salão] um sistema desktop para organizar os agendamentos
das clientes e o programa de fidelidade, usando POO, JavaFX e JPA.

**Específicos:**
1. Entender com a responsável pelo salão como ela marca os horários e controla a fidelidade hoje.
2. Levantar os requisitos em conversa com ela e observando o dia a dia do salão.
3. Modelar clientes, serviços, agendamentos e registros de fidelidade e mapear com JPA.
4. Fazer telas simples em JavaFX, pensadas para quem não tem muita prática com computador.
5. Validar com a responsável, instalar no computador do salão e ensinar a usar.

## Justificativa

O [nome do salão] anotava os horários e os pontos de fidelidade em [caderno / cartão de papel / agenda].
Com isso [descrever o problema real: horário marcado duas vezes, cartão perdido, dificuldade de saber
quem já tinha direito ao serviço grátis]. O salão não tem como pagar um sistema sob medida, e o
conteúdo de POO II permitiu fazer um programa que roda no computador do salão sem internet e sem
mensalidade.

## Síntese das atividades desenvolvidas

| Data | Atividade |
|---|---|
| [__/11] | Apresentação do projeto, formação da equipe, termos de imagem e LGPD |
| [__/11] | Primeira visita ao salão e aceite da parceria |
| [__/11] | Levantamento de requisitos com a responsável (entrevista e observação) |
| [__/11] | Modelagem de classes e mapeamento JPA |
| [__/12] | Telas JavaFX e regras de negócio; versão 1 mostrada à responsável |
| [__/12] | Ajustes pedidos por ela, consultas JPQL, manual do usuário |
| [__/12] | Instalação no computador do salão e capacitação |
| 04/12 | Seminário de encerramento e entrega do relatório |

Funcionalidades entregues: tela inicial com a agenda do dia; cadastro de clientes; agendamentos com
concluir e cancelar; programa de fidelidade com registro de pontos e uso da recompensa (10 pontos =
1 serviço grátis); histórico por cliente; cadastro de serviços e preços; cópia de segurança automática.

## Aspectos positivos

- [Retorno da responsável sobre o sistema, com uma frase dela se possível]
- [O que o salão passou a fazer: por exemplo, ver a agenda do dia na tela inicial em vez de folhear o caderno]
- A equipe praticou herança e polimorfismo num caso real (registro de ponto e uso de recompensa),
  relacionamentos JPA e consultas JPQL.
- [Outro aprendizado da equipe]

## Dificuldades encontradas

- [Mudança de requisito: por exemplo, a responsável pediu para registrar o ponto à mão em vez de automático. Como foi resolvido]
- [Agenda da responsável para as visitas. Como foi resolvido]
- [Computador do salão: versão do Java, espaço, etc. Como foi resolvido]
- O pedido de funcionar no celular: como a disciplina pede JavaFX desktop, a solução foi fazer as
  telas se ajustarem a janelas pequenas.

## Números

- **Nº de atendimentos:** [visitas + validações + capacitação]
- **Nº de estudantes (por curso):** [x] de Engenharia de Software
- **Nº de participantes externos:** [pessoas do salão que participaram]
- **Nº de docentes / técnicos:** [1 docente + técnicos do laboratório, se houver]
- **Nº de parcerias e especificação:** 1, [nome do salão], pequeno empreendedor local (salão de beleza)

## Outras informações / resultados relevantes

- Repositório: https://github.com/raphaellamatos26-hash/agenda-salao
- Manual do usuário: `docs/manual-do-usuario.md`
- Uso após a implantação: [como o salão está usando]
- Continuidade: [ex.: lembrete de horário por WhatsApp, relatório mensal de serviços]

## Anexo I: fotos

[Fotos das visitas e da capacitação, só de quem assinou o termo de uso de imagem e sem dados de
clientes visíveis na tela]

## Anexo II: assinaturas

[Lista assinada pelos estudantes da equipe]

## Checklist antes de entregar

- [ ] Números do campo Resultados batem com os registros de encontros e listas de presença
- [ ] Termos de uso de imagem assinados para todas as pessoas nas fotos
- [ ] Lista de assinaturas dos estudantes anexada
- [ ] Manual do usuário e link do repositório citados
- [ ] Relatório revisado pelo professor antes do envio à coordenação
