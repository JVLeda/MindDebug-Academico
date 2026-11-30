# Responsabilidades por ator

## Objetivo

O sistema e organizado pelos quatro atores do projeto. Cada ator tem o proprio pacote de controllers e de telas (`controller.<ator>` e `view.<ator>`); o que e usado por mais de um ator fica em `comum`. Assim cada integrante desenvolve, testa e apresenta a sua parte sem repetir regra de negocio nem acesso ao banco.

O menu de cada perfil vem do proprio modelo, por polimorfismo: `Usuario.getItensDeMenu()` e `getItensDaMateria()`, sobrescritos em `Administrador`, `Professor`, `Monitor` e `Estudante`. A tela nao testa o tipo do usuario.

## Administrador do sistema (Joao Vitor)

- Estrutura academica: cursos, periodos letivos e disciplinas, com a designacao do professor responsavel. Telas `TelaCursos`, `TelaPeriodos` e `TelaGestaoDisciplinas`; controller `EstruturaAcademicaController`.
- Contas de usuario, com troca de senha obrigatoria no primeiro acesso: `TelaUsuarios` e `UsuarioController`.
- Matriz de permissoes por perfil, que so restringe o que o perfil ja pode fazer: `TelaPermissoes` e `PermissaoController`.
- Enturmacao de alunos e monitores nas disciplinas: `TelaEnturmacao` e `EnturmacaoController`.
- Painel com indicadores e o log de auditoria (gestao de contas, estrutura, permissoes, enturmacao, monitores e candidaturas): `TelaPainelAdministrador` e `PainelAdministradorController`. O painel mostra tambem os indicadores agregados da nova funcionalidade (simulados aplicados, planos de reforco abertos e concluidos, ganho medio), sem nenhum resultado individual.
- Dentro de uma disciplina, acompanha o dashboard, os monitores e os resultados dos simulados (so numeros da turma).
- Nao cria aula, grupo, questao nem simulado e nao apaga conteudo pedagogico de outra pessoa (RN01J).

## Professor (Alessandro)

- Planejamento de aulas com titulo, data, descricao e media de entendimento esperada: `TelaAulas` e `AulaController`. Cada aula pode ser ligada aos objetos de conhecimento da matriz ENADE que ela trabalha.
- Dashboard de entendimento com media por aula, status, alerta de aula abaixo da media esperada e o antes x depois dos planos de reforco: `TelaDashboard`.
- Monitores da disciplina, horarios dos monitores e candidaturas: `TelaMonitoresDaMateria`, `TelaHorariosDosMonitores`, `MonitoresDaMateriaController` e `HorarioMonitorController`.
- Grupos de estudo e atividades dos grupos: `TelaGruposEstudo`, `TelaAtividadesDosGrupos`, `GrupoEstudoController` e `AtividadeController`.
- Nova funcionalidade:
  - banco de questoes classificado pela matriz ENADE (componente, competencia, objeto de conhecimento e dificuldade), com aprovacao antes do uso: `TelaBancoDeQuestoes` e `BancoDeQuestoesController`;
  - simulados ENADE (criar, escolher as questoes aprovadas, publicar, encerrar) e correcao das discursivas pela rubrica: `TelaSimulados` e `SimuladoController`;
  - planos de reforco, do simulado diagnostico ate a reavaliacao: `TelaPlanosReforco` e `PlanoReforcoController`.

## Aluno (Hugo)

- Escolha e matricula nas disciplinas: `TelaEscolherDisciplina` e `MatriculaController`; cadastro da propria conta em `TelaCadastroAluno`.
- Feedback de entendimento de 0 a 10 por aula, vendo so a media da turma: `TelaFeedback`, `TelaMinhasAulas` e `FeedbackController`.
- Atividades dos grupos de que participa: `TelaMinhasAtividades` e `EntregaController`.
- Candidatura a monitoria: `TelaCandidatura` e `CandidaturaController`.
- Pedido de ajuda a um monitor: `TelaMonitoria` e `SolicitacaoController`.
- Nova funcionalidade: responder os simulados ENADE publicados (cada resposta gravada na hora), ver o proprio relatorio com a justificativa de cada alternativa e enviar a percepcao anonima do simulado: `TelaMeusSimulados` e `SimuladoAlunoController`.

## Monitor (Henrique)

- Horarios designados em todas as disciplinas que atende: `TelaMeusHorarios` e `HorarioMonitorController`.
- Pedidos de ajuda dos alunos (aceitar ou recusar): `TelaMonitoria` e `SolicitacaoController`.
- Entrada nos grupos de estudo da disciplina para ajudar: `TelaGruposEConversas` e `GrupoEstudoController`.
- Acompanhamento do dashboard da turma e moderacao dos chats e materiais da disciplina.
- Nova funcionalidade: acompanha os resultados dos simulados (so numeros da turma) e os planos de reforco da disciplina, que conduz com o grupo de estudo.

## Comum a todos

- Login, troca de senha e saida: `TelaLogin`, `TelaTrocaSenha` e `AutenticacaoController`.
- Chat geral, chat da equipe, chats por aula e chats dos grupos: `TelaChat`, `TelaChatsPorAula`, `TelaGruposEConversas` e `ChatController`.
- Materiais da disciplina: `TelaMateriais` e `MaterialController`.
- Painel de resultados dos simulados (professor, monitores e administrador; o aluno nao ve): `TelaResultadosSimulados` e `ResultadosSimuladoController`.

## Integracao e persistencia

- `SistemaMindDebug` cria e entrega o controller de cada modulo; as telas chamam direto o controller do ator, por exemplo `getSimulados().publicar(...)`.
- `ControllerBase` concentra as verificacoes usadas por mais de um modulo: permissao do perfil somada a matriz de permissoes, professor da disciplina e registro no log de auditoria.
- O SQL fica so no pacote `dao`. `BancoDao` carrega tudo na abertura do sistema; os outros DAOs gravam cada operacao na hora. `EsquemaBanco` cria as tabelas e os dados fixos (perfis, permissoes e a matriz ENADE).
- As classes do pacote `model` guardam os dados e as regras de negocio. A tela nao decide regra nenhuma: mostra os dados e repassa as acoes, uma classe `Acao...` por botao.

## Criterios de validacao

- Cada ator acessa so as funcoes do proprio papel; a recusa vem do controller, mesmo que a tela seja aberta por outro caminho.
- O aluno ve so a media da turma e o proprio resultado; o painel de resultados mostra so numeros da turma, e a percepcao aparece com 5 ou mais respostas.
- O administrador cadastra estrutura e contas, le os indicadores agregados e nao altera conteudo pedagogico.
- Cada alteracao e validada com a compilacao completa e com todas as classes de `test` (as de integracao precisam do MySQL ativo).
