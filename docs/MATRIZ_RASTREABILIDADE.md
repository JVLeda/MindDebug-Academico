# Matriz de rastreabilidade

Os codigos sao os das provas de BD e ES de cada ator (sufixo J = Administrador, A = Professor, Y = Aluno, H = Monitor). A nova funcionalidade usa os codigos NF. Os nomes de classe sao os do codigo atual; "Roteiro" indica o passo de `docs/ROTEIRO_VALIDACAO_SISTEMA.md` que cobre o item na interface.

## Comum a todos os atores

| Codigo | Regra ou requisito | Ator | Componentes | Evidencia |
| --- | --- | --- | --- | --- |
| RF01H, RF1A, RN1A | Login com usuario e senha; conta desativada nao entra | Todos | `TelaLogin`, `AutenticacaoController`, `Usuario.autenticar` | `ControllersPorAtorTest`, `AceiteFase1IntegracaoTest`, Roteiro 1 |
| RN2A | Cada ator acessa so as funcoes do proprio papel | Todos | `Usuario.getItensDeMenu` e `getItensDaMateria` (polimorfismo), `ControllerBase`, `MatrizPermissoes` | `MenuEIndicadoresTest`, `PermissoesPorPerfilTest`, `ControllersPorAtorTest` |
| RN3A | A nota individual fica oculta; so a media da turma aparece | Aluno, Professor | `TelaFeedback`, `TelaMinhasAulas`, `TelaDashboard`, `Materia.calcularMediaGeral` | `MenuEIndicadoresTest`, `Fase5SemBancoTest`, Roteiro 4 |

## Administrador do sistema

| Codigo | Regra ou requisito | Componentes | Evidencia |
| --- | --- | --- | --- |
| RF04J | Cursos, periodos letivos, disciplinas e professor responsavel; curso com disciplinas nao e excluido | `TelaCursos`, `TelaPeriodos`, `TelaGestaoDisciplinas`, `EstruturaAcademicaController`, `CursoDao`, `PeriodoDao`, `MateriaDao` | `AceiteFase1IntegracaoTest`, `AceiteFase3IntegracaoTest`, `EstruturaAcademicaDaoIntegracaoTest` |
| RF05J | Contas, perfis, matriz de permissoes (so restringe) e enturmacao | `TelaUsuarios`, `TelaPermissoes`, `TelaEnturmacao`, `UsuarioController`, `PermissaoController`, `EnturmacaoController` | `AdministradorSemBancoTest`, `AceiteFase3IntegracaoTest`, `PermissoesEAuditoriaDaoIntegracaoTest` |
| RN01J | O administrador nao cria nem apaga conteudo pedagogico (aula, grupo, questao, simulado, avaliacao) | `ControllerBase.exigirProfessorDaMateria`, `Usuario.podeApagarConteudoDe` | `AdministradorTest`, `ControllersPorAtorTest`, `Fase4SemBancoTest`, `Fase5SemBancoTest` |
| RN02J | Login e e-mail unicos; conta criada por outra pessoa troca a senha no primeiro acesso | `UsuarioController`, `TelaTrocaSenha`, tabela `usuarios` (`UNIQUE`) | `AceiteFase1IntegracaoTest`, `AceiteFase3IntegracaoTest`, `EsquemaBancoTest` |
| ES 2 | Painel com indicadores e log de auditoria das acoes de gestao | `TelaPainelAdministrador`, `PainelAdministradorController`, `LogAuditoriaDao` | `LogAuditoriaTest`, `AceiteFase3IntegracaoTest` |

## Professor

| Codigo | Regra ou requisito | Componentes | Evidencia |
| --- | --- | --- | --- |
| RF2A | Registrar aulas com titulo, data e descricao | `TelaAulas`, `AulaController`, `AulaDao` | `Fase4SemBancoTest`, `AceiteFase4IntegracaoTest` |
| RF3A | Media de entendimento esperada por aula; abaixo dela a aula entra no alerta do dashboard | `Aula.precisaAcaoDeReforco`, `TelaDashboard` | `AulaStatusTest`, `AulaIntervencaoPedagogicaTest`, `AceiteFase4IntegracaoTest` |
| RF4A | Um ou mais monitores na disciplina, sem repetir o mesmo | `TelaMonitoresDaMateria`, `MonitoresDaMateriaController` | `Fase4SemBancoTest`, `AceiteFase1IntegracaoTest` |
| RF5A, RF7A | Grupos de estudo com alunos e monitores | `TelaGruposEstudo`, `GrupoEstudoController`, `GrupoEstudo` | `Fase4SemBancoTest`, `AceiteFase4IntegracaoTest` |
| RF6A | Atividades para os grupos, com prazo e avaliacao das entregas | `TelaAtividadesDosGrupos`, `AtividadeController`, `Atividade` | `Fase4SemBancoTest`, `AceiteFase4IntegracaoTest` |
| RF8A, RF9A, RF10A | Chat da equipe (professor e monitores), chat geral e chats dos grupos | `TelaChat`, `TelaGruposEConversas`, `ChatController` | `ControllersPorAtorTest`, `AceiteFase4IntegracaoTest` |

## Aluno

| Codigo | Regra ou requisito | Componentes | Evidencia |
| --- | --- | --- | --- |
| RF01 (Y) | Feedback de 0 a 10 com comentario, um por aula (o novo substitui o anterior) | `TelaFeedback`, `FeedbackController`, `Aula.registrarFeedback` | `ValidadorTest`, `AulaIntervencaoPedagogicaTest`, `AceiteFase4IntegracaoTest` |
| RF02 (Y) | Chats com alunos, monitores e professor | `TelaChat`, `TelaChatsPorAula`, `TelaGruposEConversas` | `PedagogicoDaoIntegracaoTest`, `AceiteFase4IntegracaoTest` |
| RF03 (Y) | Candidatura a monitoria, respondida pelo professor | `TelaCandidatura`, `CandidaturaController`, `CandidaturaMonitoria` | `Fase4SemBancoTest`, `AceiteFase4IntegracaoTest` |
| RF04 (Y) | Receber e entregar atividades | `TelaMinhasAtividades`, `EntregaController` | `Fase4SemBancoTest`, `AceiteFase4IntegracaoTest` |
| ES 2 | Matricula nas disciplinas e pedido de monitoria | `TelaEscolherDisciplina`, `MatriculaController`, `TelaMonitoria`, `SolicitacaoController` | `ControllersPorAtorTest`, `PersistenciaIntegracaoTest` |

## Monitor

| Codigo | Regra ou requisito | Componentes | Evidencia |
| --- | --- | --- | --- |
| RF02H, RF03H | Conversas no grupo de estudo e na disciplina | `TelaGruposEConversas`, `TelaChat`, `ChatController` | `AceiteFase4IntegracaoTest` |
| RF04H | Receber pedidos de ajuda e entrar no grupo para ajudar | `TelaMonitoria`, `SolicitacaoController`, `GrupoEstudoController.entrarNoGrupoComoMonitor` | `Fase4SemBancoTest`, `AceiteFase4IntegracaoTest` |
| RF05H | Ver os horarios designados | `TelaMeusHorarios`, `TelaHorariosDosMonitores`, `HorarioMonitorController` | `HorarioMonitorTest`, `Fase4SemBancoTest`, `AceiteFase4IntegracaoTest` |
| RF06H (adaptado) | A prova pedia participar do quiz. Com o simulado ENADE, o monitor nao responde simulado (so o aluno); ele acompanha os resultados da turma e os planos de reforco | `TelaResultadosSimulados`, `TelaPlanosReforco` | `Fase5SemBancoTest` |

## Nova funcionalidade: plano de reforco com simulado ENADE

| Codigo | Regra ou requisito | Ator | Componentes | Evidencia |
| --- | --- | --- | --- | --- |
| NF01 | Matriz ENADE 2026 de Engenharia da Computacao (fontes, competencias, objetos de conhecimento) gravada como dado fixo | Todos | `EsquemaBanco`, `MatrizEnadeDao`, `MatrizEnade` | `EsquemaBancoTest`, `AceiteFase5IntegracaoTest` |
| NF02 | Banco de questoes classificado pela matriz; competencia e objeto do mesmo componente; objetiva com 5 alternativas e justificativas; so questao aprovada entra em simulado; questao usada nao e excluida | Professor | `TelaBancoDeQuestoes`, `BancoDeQuestoesController`, `ItemAvaliacao`, `QuestaoObjetiva`, `QuestaoDiscursiva`, `ItemDao` | `ExcecoesTest`, `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |
| NF03 | Simulado com finalidade definida antes; depois de publicado as questoes e a finalidade nao mudam | Professor | `TelaSimulados`, `SimuladoController`, `Simulado`, `SimuladoDao` | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |
| NF04 | Cada resposta e gravada na hora e pode ser trocada ate finalizar; o aluno ve so o proprio relatorio | Aluno | `TelaMeusSimulados`, `SimuladoAlunoController`, `Participacao`, `Usuario.criarParticipacao` | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |
| NF05 | Discursiva corrigida pela rubrica (4 criterios de 0 a 10); a nota e a media dos criterios | Professor | `SimuladoController.corrigirDiscursiva`, `RespostaDiscursiva`, `CriterioRubrica`, tabela `notas_criterio` | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |
| NF06 | Painel da turma: participacao, media, acertos por objeto e por competencia, escolhas por alternativa e cobertura da matriz (`JOIN`, `COUNT`, `SUM`, `GROUP BY`, `LEFT JOIN`); nunca chamado de Conceito Enade | Professor, Monitor, Administrador | `TelaResultadosSimulados`, `ResultadosSimuladoController`, `PainelSimuladoDao` | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |
| NF07 | Percepcao anonima (sem chave estrangeira para o aluno), mostrada so com 5 ou mais respostas | Aluno | `SimuladoAlunoController.enviarPercepcao`, `PercepcaoSimulado`, `Simulado.temPercepcoesSuficientes` | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |
| NF08 | Aula ligada aos objetos de conhecimento que trabalha | Professor | `TelaAulas`, `AulaController.vincularObjeto`, tabela `aulas_objetos` | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |
| NF09 | Plano de reforco: objeto abaixo de 60% no diagnostico, plano com aula e grupo, reavaliacao com outro simulado e antes x depois | Professor, Monitor | `TelaPlanosReforco`, `PlanoReforcoController`, `PlanoReforco`, `PlanoReforcoDao`, `TelaDashboard` | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |
| NF10 | Indicadores agregados para o administrador, sem resultado individual | Administrador | `TelaPainelAdministrador`, `PainelAdministradorController` | `Fase5SemBancoTest` |

## Uso da matriz

Toda alteracao atualiza a linha afetada: o ator responsavel, o componente modificado e o teste que comprova. O roteiro de validacao cobre o que depende do MySQL e da interface grafica.
