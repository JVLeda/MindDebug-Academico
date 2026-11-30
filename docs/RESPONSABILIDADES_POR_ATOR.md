# Responsabilidades por ator

## Objetivo

O sistema é organizado pelos quatro atores do projeto. Cada ator tem o próprio pacote de controllers e de telas (`controller.<ator>` e `view.<ator>`); o que é usado por mais de um ator fica em `comum`. Assim cada integrante desenvolve, testa e apresenta a sua parte sem repetir regra de negócio nem acesso ao banco.

O menu de cada perfil vem do próprio modelo, por polimorfismo: `Usuario.getItensDeMenu()` e `getItensDaMateria()`, sobrescritos em `Administrador`, `Professor`, `Monitor` e `Estudante`. A tela não testa o tipo do usuário.

## Administrador do sistema (João Vitor)

- Estrutura acadêmica: cursos, períodos letivos e disciplinas, com a designação do professor responsável. Telas `TelaCursos`, `TelaPeriodos` e `TelaGestaoDisciplinas`; controller `EstruturaAcademicaController`.
- Contas de usuário, com troca de senha obrigatória no primeiro acesso: `TelaUsuarios` e `UsuarioController`.
- Matriz de permissões por perfil, que só restringe o que o perfil já pode fazer: `TelaPermissoes` e `PermissaoController`.
- Enturmação de alunos e monitores nas disciplinas: `TelaEnturmacao` e `EnturmacaoController`.
- Painel com indicadores e o log de auditoria (gestão de contas, estrutura, permissões, enturmação, monitores e candidaturas): `TelaPainelAdministrador` e `PainelAdministradorController`. O painel mostra também os indicadores agregados da nova funcionalidade (simulados aplicados, planos de reforço abertos e concluídos, ganho médio), sem nenhum resultado individual.
- Dentro de uma disciplina, acessa o dashboard, os monitores, os horários dos monitores, a monitoria, os materiais, os resultados dos simulados (só números da turma), o chat geral, o chat da equipe e os chats por aula, conforme `Administrador.getItensDaMateria()`.
- Não cria aula, grupo, questão nem simulado e não apaga conteúdo pedagógico de outra pessoa (RN01J).

## Professor (Alessandro)

- Planejamento de aulas com título, data, descrição e média de entendimento esperada: `TelaAulas` e `AulaController`. Cada aula pode ser ligada aos objetos de conhecimento da matriz ENADE que ela trabalha.
- Dashboard de entendimento com média por aula, status, alerta de aula abaixo da média esperada e o antes x depois dos planos de reforço: `TelaDashboard`.
- Monitores da disciplina, horários dos monitores e candidaturas: `TelaMonitoresDaMateria`, `TelaHorariosDosMonitores`, `MonitoresDaMateriaController` e `HorarioMonitorController`.
- Grupos de estudo e atividades dos grupos: `TelaGruposEstudo`, `TelaAtividadesDosGrupos`, `GrupoEstudoController` e `AtividadeController`.
- Nova funcionalidade:
  - banco de questões classificado pela matriz ENADE (componente, competência, objeto de conhecimento e dificuldade), com aprovação antes do uso: `TelaBancoDeQuestoes` e `BancoDeQuestoesController`;
  - simulados ENADE (criar, escolher as questões aprovadas, publicar, encerrar) e correção das discursivas pela rubrica: `TelaSimulados` e `SimuladoController`;
  - planos de reforço, do simulado diagnóstico até a reavaliação: `TelaPlanosReforco` e `PlanoReforcoController`.

## Aluno (Hugo)

- Escolha e matrícula nas disciplinas: `TelaEscolherDisciplina` e `MatriculaController`; cadastro da própria conta em `TelaCadastroAluno`.
- Feedback de entendimento de 0 a 10 por aula, vendo só a média da turma: `TelaFeedback`, `TelaMinhasAulas` e `FeedbackController`.
- Atividades dos grupos de que participa: `TelaMinhasAtividades` e `EntregaController`.
- Candidatura a monitoria: `TelaCandidatura` e `CandidaturaController`.
- Pedido de ajuda a um monitor: `TelaMonitoria` e `SolicitacaoController`.
- Nova funcionalidade: responder os simulados ENADE publicados (cada resposta gravada na hora), ver o próprio relatório com a justificativa de cada alternativa e enviar a percepção anônima do simulado: `TelaMeusSimulados` e `SimuladoAlunoController`.

## Monitor (Henrique)

- Horários designados em todas as disciplinas que atende: `TelaMeusHorarios` e `HorarioMonitorController`.
- Pedidos de ajuda dos alunos (aceitar ou recusar): `TelaMonitoria` e `SolicitacaoController`.
- Entrada nos grupos de estudo da disciplina para ajudar: `TelaGruposEConversas` e `GrupoEstudoController`.
- Acompanhamento do dashboard da turma e moderação dos chats e materiais da disciplina.
- Nova funcionalidade: acompanha os resultados dos simulados (só números da turma) e os planos de reforço da disciplina, que conduz com o grupo de estudo.

## Comum a todos

- Escolha de curso, período e disciplina: `TelaEscolherDisciplina`, usada pelos quatro atores; a matrícula do aluno continua a cargo do `MatriculaController`.
- Aviso de acesso negado: `TelaSemPermissao`.
- Login, troca de senha e saída: `TelaLogin`, `TelaTrocaSenha` e `AutenticacaoController`.
- Chat geral, chat da equipe, chats por aula e chats dos grupos: `TelaChat`, `TelaChatsPorAula`, `TelaGruposEConversas` e `ChatController`.
- Materiais da disciplina: `TelaMateriais` e `MaterialController`.
- Painel de resultados dos simulados (professor, monitores e administrador; o aluno não vê): `TelaResultadosSimulados` e `ResultadosSimuladoController`.

## Integração e persistência

- `SistemaMindDebug` cria e entrega o controller de cada módulo; as telas chamam direto o controller do ator, por exemplo `getSimulados().publicar(...)`.
- `ControllerBase` concentra as verificações usadas por mais de um módulo: permissão do perfil somada à matriz de permissões, professor da disciplina e registro no log de auditoria.
- O SQL fica só no pacote `dao`. `BancoDao` carrega tudo na abertura do sistema; os outros DAOs gravam cada operação na hora. `EsquemaBanco` cria as tabelas e os dados fixos (perfis, permissões e a matriz ENADE).
- As classes do pacote `model` guardam os dados e as regras de negócio. A tela não decide regra nenhuma: mostra os dados e repassa as ações, uma classe `Acao...` por botão.

## Critérios de validação

- Cada ator acessa só as funções do próprio papel; a recusa vem do controller, mesmo que a tela seja aberta por outro caminho.
- O aluno vê só a média da turma e o próprio resultado; o painel de resultados mostra só números da turma, e a percepção aparece com 5 ou mais respostas.
- O administrador cadastra estrutura e contas, lê os indicadores agregados e não altera conteúdo pedagógico.
- Cada alteração é validada com a compilação completa e com todas as classes de `test` (as de integração precisam do MySQL ativo).
