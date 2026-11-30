# Matriz de rastreabilidade

Os códigos são os das provas de BD e ES de cada ator (sufixo J = Administrador, A = Professor, Y = Aluno, H = Monitor). A nova funcionalidade usa os códigos NF. Os nomes de classe são os do código atual; "Roteiro" indica o passo de `docs/ROTEIRO_VALIDACAO_SISTEMA.md` que cobre o item na interface.

## Comum a todos os atores

| Código | Regra ou requisito | Ator | Componentes | Evidência |
| --- | --- | --- | --- | --- |
| RF01H, RF1A, RN1A | Login com usuário e senha; conta desativada não entra | Todos | `TelaLogin`, `AutenticacaoController`, `Usuario.autenticar` | `ControllersPorAtorTest`, `ContasEEstruturaIntegracaoTest`, `UsuarioTest`, Roteiro 1 |
| RN2A | Cada ator acessa só as funções do próprio papel | Todos | `Usuario.getItensDeMenu` e `getItensDaMateria` (polimorfismo), `ControllerBase`, `MatrizPermissoes`, `TelaSemPermissao` | `MenuEIndicadoresTest`, `PermissoesPorPerfilTest`, `PermissaoPadraoTest`, `ControllersPorAtorTest`, Roteiro 5 |
| RN3A | A nota individual fica oculta; só a média da turma aparece | Aluno, Professor | `TelaFeedback`, `TelaMinhasAulas`, `TelaDashboard`, `Materia.calcularMediaGeral` | `MenuEIndicadoresTest`, `SimuladoEPlanoReforcoSemBancoTest`, Roteiro 8, 18 |
| ES 2 (ambiente) | Configuração da conexão e diagnóstico de indisponibilidade sem expor senha | Todos | `Conexao`, `AcessoBanco.mensagemDeConexaoIndisponivel` | `ConexaoTest`, `DiagnosticoBancoTest` |
| RF8A, RF02 (Y) | Hora e autoria na exibição das mensagens | Todos | `Mensagem`, `PainelChat` | `DataHoraTest` |

## Administrador do sistema

| Código | Regra ou requisito | Componentes | Evidência |
| --- | --- | --- | --- |
| RF04J | Cursos, períodos letivos, disciplinas e professor responsável; curso com disciplinas não é excluído | `TelaCursos`, `TelaPeriodos`, `TelaGestaoDisciplinas`, `EstruturaAcademicaController`, `CursoDao`, `PeriodoDao`, `MateriaDao` | `ContasEEstruturaIntegracaoTest`, `AdministradorIntegracaoTest`, `EstruturaAcademicaDaoIntegracaoTest`, `EstruturaAcademicaTest` |
| RF05J | Contas, perfis, matriz de permissões (só restringe) e enturmação | `TelaUsuarios`, `TelaPermissoes`, `TelaEnturmacao`, `UsuarioController`, `PermissaoController`, `EnturmacaoController` | `AdministradorSemBancoTest`, `AdministradorIntegracaoTest`, `PermissoesEAuditoriaDaoIntegracaoTest`, `PermissaoPadraoTest` |
| RN01J | O administrador não cria nem apaga conteúdo pedagógico (aula, grupo, questão, simulado, avaliação) | `ControllerBase.exigirProfessorDaMateria`, `Usuario.podeApagarConteudoDe` | `AdministradorTest`, `ControllersPorAtorTest`, `ProfessorAlunoMonitorSemBancoTest`, `SimuladoEPlanoReforcoSemBancoTest` |
| RN02J | Login e e-mail únicos; conta criada por outra pessoa troca a senha no primeiro acesso | `UsuarioController`, `TelaTrocaSenha`, tabela `usuarios` (`UNIQUE`) | `ContasEEstruturaIntegracaoTest`, `AdministradorIntegracaoTest`, `EsquemaBancoTest` |
| ES 2 | Painel com indicadores e log de auditoria das ações de gestão | `TelaPainelAdministrador`, `PainelAdministradorController`, `LogAuditoriaDao` | `LogAuditoriaTest`, `AdministradorIntegracaoTest` |

## Professor

| Código | Regra ou requisito | Componentes | Evidência |
| --- | --- | --- | --- |
| RF2A | Registrar aulas com título, data e descrição | `TelaAulas`, `AulaController`, `AulaDao` | `ProfessorAlunoMonitorSemBancoTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF3A | Média de entendimento esperada por aula; abaixo dela a aula entra no alerta do dashboard | `Aula.precisaAcaoDeReforco`, `TelaDashboard` | `AulaStatusTest`, `AulaIntervencaoPedagogicaTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF4A | Um ou mais monitores na disciplina, sem repetir o mesmo | `TelaMonitoresDaMateria`, `MonitoresDaMateriaController` | `ProfessorAlunoMonitorSemBancoTest`, `ContasEEstruturaIntegracaoTest` |
| RF5A, RF7A | Grupos de estudo com alunos e monitores | `TelaGruposEstudo`, `GrupoEstudoController`, `GrupoEstudo` | `ProfessorAlunoMonitorSemBancoTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF6A | Atividades para os grupos, com prazo e avaliação das entregas | `TelaAtividadesDosGrupos`, `AtividadeController`, `Atividade` | `ProfessorAlunoMonitorSemBancoTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF8A, RF9A, RF10A | Chat da equipe (professor e monitores), chat geral e chats dos grupos | `TelaChat`, `TelaGruposEConversas`, `ChatController` | `ControllersPorAtorTest`, `ProfessorAlunoMonitorIntegracaoTest` |

## Aluno

| Código | Regra ou requisito | Componentes | Evidência |
| --- | --- | --- | --- |
| RF01 (Y) | Feedback de 0 a 10 com comentario, um por aula (o novo substitui o anterior) | `TelaFeedback`, `FeedbackController`, `Aula.registrarFeedback` | `ValidadorTest`, `AulaIntervencaoPedagogicaTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF02 (Y) | Chats com alunos, monitores e professor | `TelaChat`, `TelaChatsPorAula`, `TelaGruposEConversas` | `PedagogicoDaoIntegracaoTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF03 (Y) | Candidatura a monitoria, respondida pelo professor | `TelaCandidatura`, `CandidaturaController`, `CandidaturaMonitoria` | `ProfessorAlunoMonitorSemBancoTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF04 (Y) | Receber e entregar atividades | `TelaMinhasAtividades`, `EntregaController` | `ProfessorAlunoMonitorSemBancoTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| ES 2 | Matrícula nas disciplinas e pedido de monitoria | `TelaEscolherDisciplina`, `TelaCadastroAluno`, `MatriculaController`, `UsuarioController`, `TelaMonitoria`, `SolicitacaoController` | `ControllersPorAtorTest`, `PersistenciaIntegracaoTest` |

## Monitor

| Código | Regra ou requisito | Componentes | Evidência |
| --- | --- | --- | --- |
| RF02H, RF03H | Conversas no grupo de estudo e na disciplina | `TelaGruposEConversas`, `TelaChat`, `ChatController` | `ProfessorAlunoMonitorIntegracaoTest` |
| RF04H | Receber pedidos de ajuda e entrar no grupo para ajudar | `TelaMonitoria`, `SolicitacaoController`, `GrupoEstudoController.entrarNoGrupoComoMonitor` | `ProfessorAlunoMonitorSemBancoTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF05H | Ver os horários designados | `TelaMeusHorarios`, `TelaHorariosDosMonitores`, `HorarioMonitorController` | `HorarioMonitorTest`, `ProfessorAlunoMonitorSemBancoTest`, `ProfessorAlunoMonitorIntegracaoTest` |
| RF06H (adaptado) | A prova pedia participar do quiz. Com o simulado ENADE, o monitor não responde simulado (só o aluno); ele acompanha os resultados da turma e os planos de reforço | `TelaResultadosSimulados`, `TelaPlanosReforco` | `SimuladoEPlanoReforcoSemBancoTest` |
| RF07H a RF10H (adaptado) | Acesso à disciplina e aos grupos; uso de materiais e chats; quiz adaptado para acompanhar simulados e reforço | `TelaEscolherDisciplina`, `TelaMeusHorarios`, `TelaGruposEConversas`, `TelaMateriais`, `MaterialController`, `TelaChat`, `TelaChatsPorAula`, `TelaResultadosSimulados`, `TelaPlanosReforco` | `MenuEIndicadoresTest`, `ControllersPorAtorTest`, `ProfessorAlunoMonitorIntegracaoTest`, `SimuladoEPlanoReforcoSemBancoTest`, Roteiro 16 |
| Briefing | Acompanhar o dashboard da turma e moderar chats e materiais | `TelaDashboard`, `TelaChat`, `TelaChatsPorAula`, `TelaGruposEConversas`, `ChatController`, `TelaMateriais`, `MaterialController` | `PermissoesPorPerfilTest`, `ControllersPorAtorTest`, `PedagogicoDaoIntegracaoTest` |

## Nova funcionalidade: plano de reforço com simulado ENADE

| Código | Regra ou requisito | Ator | Componentes | Evidência |
| --- | --- | --- | --- | --- |
| NF01 | Matriz ENADE 2026 de Engenharia da Computação (fontes, competências, objetos de conhecimento) gravada como dado fixo | Todos | `EsquemaBanco`, `MatrizEnadeDao`, `MatrizEnade` | `EsquemaBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF02 | Banco de questões classificado pela matriz; competência e objeto do mesmo componente; objetiva com 5 alternativas e justificativas; só questão aprovada entra em simulado; questão usada não é excluída | Professor | `TelaBancoDeQuestoes`, `BancoDeQuestoesController`, `ItemAvaliacao`, `QuestaoObjetiva`, `QuestaoDiscursiva`, `ItemDao` | `ExcecoesTest`, `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF03 | Simulado com finalidade definida antes; depois de publicado as questões e a finalidade não mudam | Professor | `TelaSimulados`, `SimuladoController`, `Simulado`, `SimuladoDao` | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF04 | Cada resposta é gravada na hora e pode ser trocada até finalizar; o aluno vê só o próprio relatório | Aluno | `TelaMeusSimulados`, `SimuladoAlunoController`, `Participacao`, `Usuario.criarParticipacao` | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF05 | Discursiva corrigida pela rubrica (4 critérios de 0 a 10); a nota e a média dos critérios | Professor | `SimuladoController.corrigirDiscursiva`, `RespostaDiscursiva`, `CriterioRubrica`, tabela `notas_criterio` | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF06 | Painel da turma: participação, média, acertos por objeto e por competência, escolhas por alternativa e cobertura da matriz (`JOIN`, `COUNT`, `SUM`, `GROUP BY`, `LEFT JOIN`); nunca chamado de Conceito Enade | Professor, Monitor, Administrador | `TelaResultadosSimulados`, `ResultadosSimuladoController`, `PainelSimuladoDao` | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF07 | Percepção anônima (sem chave estrangeira para o aluno), mostrada só com 5 ou mais respostas | Aluno | `SimuladoAlunoController.enviarPercepcao`, `PercepcaoSimulado`, `Simulado.temPercepcoesSuficientes` | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF08 | Aula ligada aos objetos de conhecimento que trabalha | Professor | `TelaAulas`, `AulaController.vincularObjeto`, tabela `aulas_objetos` | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF09 | Plano de reforço: objeto abaixo de 60% no diagnóstico, plano com aula e grupo, reavaliação com outro simulado e antes x depois | Professor, Monitor | `TelaPlanosReforco`, `PlanoReforcoController`, `PlanoReforco`, `PlanoReforcoDao`, `TelaDashboard` | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |
| NF10 | Indicadores agregados para o administrador, sem resultado individual | Administrador | `TelaPainelAdministrador`, `PainelAdministradorController` | `SimuladoEPlanoReforcoSemBancoTest` |
| RN06 | Só quem tem vínculo com a disciplina avalia a aula, conversa nos chats e modera conteúdo | Aluno, Monitor, Professor | `ControllerBase.participaDaMateria`, `ControllerBase.atuaNaMateria`, `FeedbackController`, `ChatController`, `MaterialController` | `PermissoesDaDisciplinaSemBancoTest`, CT-23 |
| RN2A | Acesso recusado pelo controller mostra a tela de sem permissão sem travar a janela | Todos | `JanelaPrincipal.abrir`, `TelaSemPermissao` | `AcessoNegadoNaNavegacaoTest`, CT-24 |
| NF11 | Aulas, questões e cobertura usam só a matriz ENADE da área do curso e a Formação Geral | Professor | `AulaController.vincularObjeto`, `PainelSimuladoDao.coberturaDaMatriz`, `TelaAulas` | `AulaPorAreaSemBancoTest`, `CoberturaMatrizPorAreaIntegracaoTest`, CT-25 |

## Uso da matriz

Toda alteração atualiza a linha afetada: o ator responsável, o componente modificado e o teste que comprova. O roteiro de validação cobre o que depende do MySQL é da interface gráfica.
