# Casos de teste

Casos de teste no formato da aula 7 de Engenharia de Software: identificação, nível e técnica, aspecto testado, entradas, saídas esperadas, ambiente, procedimento e dependências, com cenário válido e inválido. Quase todos estão automatizados em classes da pasta `test`; a coluna "Automatizado em" indica a classe. O que depende da interface gráfica é conferido pelo `docs/ROTEIRO_VALIDACAO_SISTEMA.md`.

## Níveis e técnicas

- **Unidade:** classes do modelo e o `Validador`, sem banco (`test/model`, `test/util`, `test/excecao`).
- **Integração:** controller e DAO juntos, sem banco, com recusas que acontecem antes do DAO (`test/controller`), e com o MySQL real (`test/dao`, classes `...IntegracaoTest`), conferindo depois de carregar o banco de novo.
- **Sistema e validação:** o roteiro de validação, seguido na interface com os usuários de demonstração.
- **Caixa-preta:** particionamento de equivalência e valor-limite nas entradas numéricas e nos formatos (seção seguinte).
- **Regressão:** executar toda a bateria depois de cada alteração.

## Ambientes

| Código | Ambiente |
| --- | --- |
| A1 | JDK 22 ou mais novo, JavaFX SDK 24.0.2 e o projeto compilado (`docs/AMBIENTE_LOCAL.md`). Sem MySQL. |
| A2 | A1 mais o MySQL ativo (`docker compose up -d`), com as tabelas na versão atual do esquema. Os testes criam os próprios dados (siglas e logins `TESTE...`) e apagam tudo no fim. |
| A3 | A2 mais a aplicação aberta com os dados de demonstração (banco novo). |

Cada classe de teste tem um `main`. Use os comandos de compilação e execução de `docs/AMBIENTE_LOCAL.md`, informando a classe de teste no lugar de `app.Main`. Saída sem erro e código 0 significam que passou; um `AssertionError` com "FALHOU: ..." diz qual verificação falhou.

## Particionamento de equivalência e valor-limite

| Entrada | Classe válida | Classes inválidas | Valores-limite testados | Automatizado em |
| --- | --- | --- | --- | --- |
| Nota do feedback e de cada critério da rubrica | inteiro de 0 a 10 | menor que 0; maior que 10 | -1 (recusa), 0 (aceita), 10 (aceita), 11 (recusa) | `ValidadorTest`, `SimuladoEPlanoReforcoSemBancoTest` |
| Carga horária do curso é da disciplina | inteiro maior que 0 | 0; negativo; texto com letra; vazio | -1 e 0 (recusa), 1 (aceita) | `ValidadorTest` |
| Média esperada da aula | decimal de 0 a 10 | menor que 0; maior que 10 | -0,1 (recusa), 0 e 10 (aceita), 10,1 (recusa) | `ValidadorTest` |
| Semestre | 1 ou 2 | qualquer outro número | 0 e 3 (recusa), 1 e 2 (aceita) | `ValidadorTest` |
| Data | `dd/mm/aaaa` existente | dia ou mes sem zero, ano com 2 dígitos, letras, data inexistente, vazio | 29/02/2028 (aceita, ano bissexto) | `ValidadorTest` |
| Percepção do simulado (dificuldade e preparo) | inteiro de 1 a 5 | menor que 1; maior que 5 | 0 (recusa), 1 e 5 (aceita), 6 (recusa) | `ValidadorTest`, `SimuladoEPlanoReforcoSemBancoTest` |
| Alternativas da questão objetiva | cinco alternativas (A a E), uma correta | menos de cinco; nenhuma correta; duas corretas; fora de ordem | 2 alternativas (recusa); índice da correta -1 (recusa) | `SimuladoEPlanoReforcoSemBancoTest`, `ExcecoesTest` |
| Percepções para mostrar o resumo | 5 ou mais | 0 a 4 | 4 (não mostra), 5 (mostra) | `SimuladoEPlanoReforcoSemBancoTest` |
| Acertos da turma no objeto (sugestão de reforço) | menor que 60% entra na sugestão | 60% ou mais não entra; sem respostas não entra | 60% (fica fora), 57% (entra), 0% (entra) | `SimuladoEPlanoReforcoSemBancoTest` |

## Casos

### CT-01 Login com usuário e senha

| Campo | Conteúdo |
| --- | --- |
| Requisito | RF01H, RF1A, RN1A |
| Nível e técnica | Integração; caixa-preta |
| Aspecto | O login identifica o usuário e recusa senha errada e conta desativada |
| Entradas | Válido: login `prof` com a senha certa. Inválido: login `prof` com senha errada; conta desativada |
| Saídas esperadas | Válido: devolve o professor. Inválido: `AcessoNegadoException` e a mensagem `Login ou senha invalidos.` |
| Ambiente | A1 (senha) e A2 (conta desativada) |
| Procedimento | Chamar `AutenticacaoController.fazerLogin` com cada entrada |
| Dependências | Dados de demonstração em memória (`DadosDeTesteEmMemoria`) |
| Automatizado em | `ControllersPorAtorTest`, `ContasEEstruturaIntegracaoTest`, `UsuarioTest` |

### CT-02 Troca de senha no primeiro acesso

| Campo | Conteúdo |
| --- | --- |
| Requisito | RN02J |
| Nível e técnica | Integração com banco; caixa-preta |
| Aspecto | Conta criada pelo administrador exige troca de senha; a nova senha não pode ser igual a atual |
| Entradas | Válido: conta nova e senha nova diferente. Inválido: senha nova igual a atual; confirmação diferente |
| Saídas esperadas | Válido: troca gravada e a marca de troca obrigatória some. Inválido: mensagem de recusa e a senha não muda |
| Ambiente | A2 |
| Procedimento | Criar a conta pelo `UsuarioController`, recarregar o banco e conferir a marca; tentar as trocas pelo `AutenticacaoController` |
| Dependências | CT-01 |
| Automatizado em | `ContasEEstruturaIntegracaoTest`, `AdministradorIntegracaoTest`, `ControllersPorAtorTest`, `UsuarioTest` |

### CT-03 E-mail e login únicos

| Campo | Conteúdo |
| --- | --- |
| Requisito | RN02J, ES 2 |
| Nível e técnica | Integração com banco; particionamento (e-mail novo x repetido) |
| Aspecto | Não existem duas contas com o mesmo e-mail ou login |
| Entradas | Válido: e-mail novo. Inválido: e-mail já cadastrado |
| Saídas esperadas | Válido: conta gravada. Inválido: recusa com mensagem; nenhuma conta nova no banco |
| Ambiente | A2 |
| Procedimento | Cadastrar duas contas com o mesmo e-mail e contar as contas no banco |
| Dependências | Restrição `UNIQUE` da tabela `usuarios` |
| Automatizado em | `ContasEEstruturaIntegracaoTest`, `UsuarioDaoIntegracaoTest` |

### CT-04 Curso com disciplinas não é excluído

| Campo | Conteúdo |
| --- | --- |
| Requisito | RF04J, ES 2 |
| Nível e técnica | Integração com banco; cenário válido e inválido |
| Aspecto | A exclusão de curso respeita as disciplinas ligadas a ele |
| Entradas | Válido: curso sem disciplinas. Inválido: curso com uma disciplina |
| Saídas esperadas | Válido: curso apagado. Inválido: `RegraDeNegocioException` e o curso continua no banco |
| Ambiente | A2 |
| Procedimento | Criar o curso, o período e a disciplina; tentar excluir; apagar a disciplina e excluir de novo |
| Dependências | Chaves estrangeiras de `periodos` e `materias` |
| Automatizado em | `ContasEEstruturaIntegracaoTest`, `EstruturaAcademicaDaoIntegracaoTest`, `EstruturaAcademicaTest` |

### CT-05 Administrador não altera conteúdo pedagógico

| Campo | Conteúdo |
| --- | --- |
| Requisito | RN01J, RN2A |
| Nível e técnica | Integração sem banco; cenário inválido |
| Aspecto | O administrador não registra feedback, não apaga material nem mensagem de outra pessoa e não cria aula, grupo, questão, simulado ou plano |
| Entradas | Usuário `admin` chamando cada ação do professor e do aluno |
| Saídas esperadas | `AcessoNegadoException` em todas; nada muda em memória; o DAO não é chamado |
| Ambiente | A1 |
| Procedimento | Chamar os controllers com o administrador e conferir a recusa e os dados |
| Dependências | `DadosDeTesteEmMemoria` (ids afastados: se o DAO fosse chamado, o banco recusaria) |
| Automatizado em | `ControllersPorAtorTest`, `ProfessorAlunoMonitorSemBancoTest`, `SimuladoEPlanoReforcoSemBancoTest` |

### CT-06 Matriz de permissões só restringe

| Campo | Conteúdo |
| --- | --- |
| Requisito | RF05J |
| Nível e técnica | Integração sem banco e com banco |
| Aspecto | Desmarcar uma permissão bloqueia a ação; marcar não da a um perfil o que ele não pode fazer |
| Entradas | Válido: tirar `CADASTRAR_MONITOR` e `MODERAR_CONTEUDO` do professor. Inválido: dar `GERENCIAR_MATERIA` ao aluno; tirar `GERENCIAR_ESTRUTURA` do administrador |
| Saídas esperadas | O professor sem a permissão é recusado; o aluno com a permissão a mais continua sem gerenciar a matéria; a permissão de gestão do administrador não é tirada |
| Ambiente | A1 e A2 |
| Procedimento | Alterar a matriz pelo `PermissaoController` e tentar as ações; no banco, gravar e recarregar a matriz |
| Dependências | Tabelas `perfis_permissoes` e `permissoes` |
| Automatizado em | `AdministradorSemBancoTest`, `PermissoesEAuditoriaDaoIntegracaoTest`, `PermissaoPadraoTest` |

### CT-07 Feedback de entendimento

| Campo | Conteúdo |
| --- | --- |
| Requisito | RF01 (Y), RN3A |
| Nível e técnica | Unidade e integração; valor-limite |
| Aspecto | O aluno registra uma nota de 0 a 10 por aula; uma nova nota substitui a anterior; só a média da turma é mostrada |
| Entradas | Válido: notas 0, 5 e 10; segunda nota na mesma aula. Inválido: -1 e 11 |
| Saídas esperadas | Válido: um feedback por aluno na aula, com a ultima nota. Inválido: `Nota deve estar entre 0 e 10.` |
| Ambiente | A1 e A2 |
| Procedimento | Registrar pelo `FeedbackController`; recarregar o banco e conferir a nota |
| Dependências | Aluno matriculado na disciplina |
| Automatizado em | `ValidadorTest`, `AulaIntervencaoPedagogicaTest`, `ProfessorAlunoMonitorIntegracaoTest` |

### CT-08 Alerta de aula abaixo da média esperada

| Campo | Conteúdo |
| --- | --- |
| Requisito | RF3A |
| Nível e técnica | Unidade; valor-limite em torno da média esperada |
| Aspecto | A aula com média abaixo da esperada entra no alerta; o status e Crítico, Regular, Satisfatório ou Sem dados |
| Entradas | Média esperada 8 com médias da turma 8, 7, 5 e 4; médias esperadas 10, 2 e 0 nos extremos; aula sem feedback |
| Saídas esperadas | 8: Satisfatório, sem alerta. 7 e 5: Regular, com alerta (5 e o limite: três pontos abaixo da esperada). 4: Crítico. Sem feedback: Sem dados, sem alerta |
| Ambiente | A1 |
| Procedimento | Montar a aula com os feedbacks e ler `getStatusAula()` e `precisaAcaoDeReforco()` |
| Dependências | `Aula.FAIXA_REGULAR` = 3 |
| Automatizado em | `AulaStatusTest`, `AulaIntervencaoPedagogicaTest`, `ProfessorAlunoMonitorIntegracaoTest` |

### CT-09 Monitores e horários

| Campo | Conteúdo |
| --- | --- |
| Requisito | RF4A, RF05H |
| Nível e técnica | Integração sem banco; cenário válido e inválido |
| Aspecto | O mesmo monitor não entra duas vezes na disciplina; horários do mesmo monitor não se sobrepoem |
| Entradas | Válido: terca 08:00 a 10:00. Inválido: o mesmo monitor de novo; terca 09:00 a 11:00; horário que termina antes de começar |
| Saídas esperadas | Válido: o horário aparece na disciplina e para o monitor. Inválido: `RegraDeNegocioException` ou `DadoInvalidoException` |
| Ambiente | A1 |
| Procedimento | Chamar `MonitoresDaMateriaController` e `HorarioMonitorController` |
| Dependências | Monitor enturmado na disciplina |
| Automatizado em | `ProfessorAlunoMonitorSemBancoTest`, `HorarioMonitorTest` |

### CT-10 Atividades dos grupos

| Campo | Conteúdo |
| --- | --- |
| Requisito | RF6A, RF04 (Y) |
| Nível e técnica | Integração com banco |
| Aspecto | O aluno entrega e pode trocar a entrega até ela ser avaliada; o grupo com atividade não é excluído |
| Entradas | Válido: duas entregas antes da avaliação. Inválido: entrega depois da nota; excluir o grupo |
| Saídas esperadas | Válido: fica a ultima entrega, depois avaliada com nota 9. Inválido: recusa; grupo continua |
| Ambiente | A2 |
| Procedimento | Seguir o aceite da fase 4 e recarregar o banco |
| Dependências | Grupo com o aluno |
| Automatizado em | `ProfessorAlunoMonitorIntegracaoTest`, `ProfessorAlunoMonitorSemBancoTest` |

### CT-11 Banco de questões

| Campo | Conteúdo |
| --- | --- |
| Requisito | NF02 |
| Nível e técnica | Unidade e integração; particionamento e valor-limite nas alternativas |
| Aspecto | A questão e classificada pela matriz e só e aprovada completa; questão usada em simulado não é excluída |
| Entradas | Válido: objetiva com 5 alternativas e a C correta; discursiva com enunciado completo. Inválido: 2 alternativas; sem correta; competência de um componente e objeto de outro; sem dificuldade; enunciado curto |
| Saídas esperadas | Válido: questão gravada em rascunho e depois aprovada. Inválido: recusa com mensagem, nada gravado |
| Ambiente | A1 e A2 |
| Procedimento | Chamar o `BancoDeQuestoesController`; no banco, tentar excluir a questão que está num simulado |
| Dependências | Matriz ENADE cadastrada (NF01) |
| Automatizado em | `SimuladoEPlanoReforcoSemBancoTest`, `ExcecoesTest`, `SimuladoEPlanoReforcoIntegracaoTest` |

### CT-12 Simulado publicado fica fixo

| Campo | Conteúdo |
| --- | --- |
| Requisito | NF03 |
| Nível e técnica | Unidade e integração; cenário válido e inválido |
| Aspecto | Só questão aprovada entra; simulado vazio não é publicado; publicado não muda questões nem finalidade |
| Entradas | Válido: duas questões aprovadas e publicar. Inválido: questão em rascunho; publicar vazio; retirar questão depois de publicar |
| Saídas esperadas | Válido: situação Publicado. Inválido: `RegraDeNegocioException`; o simulado não muda |
| Ambiente | A1 e A2 |
| Procedimento | Chamar o `SimuladoController` |
| Dependências | CT-11 |
| Automatizado em | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |

### CT-13 Resposta do aluno ao simulado

| Campo | Conteúdo |
| --- | --- |
| Requisito | NF04, RN3A |
| Nível e técnica | Integração sem banco e com banco |
| Aspecto | Cada resposta é gravada na hora e pode ser trocada até finalizar; o relatório e só do aluno |
| Entradas | Válido: marcar A, trocar para B, responder a discursiva, finalizar. Inválido: responder depois de finalizar; responder pela participação de outro; alternativa de outra questão; texto numa objetiva; simulado em rascunho; professor respondendo |
| Saídas esperadas | Válido: fica a B; relatório com 0% e as justificativas. Inválido: recusa e nenhuma resposta muda |
| Ambiente | A1 e A2 |
| Procedimento | Chamar o `SimuladoAlunoController`; recarregar o banco e conferir as respostas |
| Dependências | CT-12; aluno matriculado |
| Automatizado em | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |

### CT-14 Correção da discursiva pela rubrica

| Campo | Conteúdo |
| --- | --- |
| Requisito | NF05 |
| Nível e técnica | Integração; valor-limite |
| Aspecto | Os quatro critérios recebem nota de 0 a 10; a nota da questão e a média; só se corrige resposta de quem finalizou |
| Entradas | Válido: 8, 6, 6 e 8. Inválido: um critério com 11; um critério faltando; resposta de quem não finalizou |
| Saídas esperadas | Válido: nota 7 e o comentario gravados. Inválido: `DadoInvalidoException`; a resposta continua sem correção |
| Ambiente | A1 e A2 |
| Procedimento | Chamar `SimuladoController.corrigirDiscursiva` |
| Dependências | CT-13 |
| Automatizado em | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |

### CT-15 Painel de resultados e percepção

| Campo | Conteúdo |
| --- | --- |
| Requisito | NF06, NF07, RN3A |
| Nível e técnica | Integração com banco (consultas agregadas); valor-limite na percepção |
| Aspecto | O painel mostra só números da turma; quem vê: professor, monitores e administrador |
| Entradas | Uma resposta errada (B) na questão com a C correta; uma percepção. Inválido: o aluno abrindo o painel |
| Saídas esperadas | Por objeto: 1 resposta e 0 acertos. Distribuição: A com 0 escolhas, B com 1, C marcada correta. Cobertura: 32 objetos, 31 sem questão. Percepção escondida com menos de 5 respostas. Aluno: `AcessoNegadoException` |
| Ambiente | A2 |
| Procedimento | Chamar o `ResultadosSimuladoController` com o monitor e com o aluno |
| Dependências | CT-13 |
| Automatizado em | `SimuladoEPlanoReforcoIntegracaoTest`, `SimuladoEPlanoReforcoSemBancoTest` |

### CT-16 Ciclo do plano de reforço

| Campo | Conteúdo |
| --- | --- |
| Requisito | NF08, NF09, NF10 |
| Nível e técnica | Integração com banco; valor-limite na meta de 60% |
| Aspecto | O objeto abaixo da meta e sugerido; o plano liga aula e grupo; a reavaliação mede o antes x depois |
| Entradas | Diagnóstico com 0% no objeto; reavaliação com 100%. Inválido: diagnóstico em rascunho; diagnóstico sem questão do objeto; segundo plano aberto para o mesmo objeto; reavaliação igual ao diagnóstico; aula de outra disciplina |
| Saídas esperadas | Plano concluído com antes 0%, depois 100% e ganho de 100 pontos; painel do administrador com o plano concluído. Inválido: `RegraDeNegocioException` e o plano não muda |
| Ambiente | A1 e A2 |
| Procedimento | Chamar o `PlanoReforcoController` depois dos casos CT-11 a CT-14; recarregar o banco |
| Dependências | CT-11 a CT-14 |
| Automatizado em | `SimuladoEPlanoReforcoSemBancoTest`, `SimuladoEPlanoReforcoIntegracaoTest` |

### CT-17 Esquema e script do banco

| Campo | Conteúdo |
| --- | --- |
| Requisito | ES 2 (persistência), NF01 |
| Nível e técnica | Unidade |
| Aspecto | O script `src/MindDebugBD.sql` tem o mesmo esquema do código; as restrições e os dados fixos estão lá |
| Entradas | `EsquemaBanco` e o script |
| Saídas esperadas | 40 tabelas; mesmas colunas e restrições; 3 fontes, 8 competências e 32 objetos da matriz |
| Ambiente | A1 |
| Procedimento | Comparar o texto do script com os comandos do esquema |
| Dependências | Nenhuma |
| Automatizado em | `ScriptBancoTest`, `EsquemaBancoTest` |

### CT-18 Dados de demonstração

| Campo | Conteúdo |
| --- | --- |
| Requisito | Fase 6 (demonstração) |
| Nível e técnica | Unidade e sistema |
| Aspecto | O banco novo abre com tudo o que a apresentação precisa |
| Entradas | Banco vazio |
| Saídas esperadas | 9 usuários (administrador, professor, monitor e 6 alunos); grade de 10 períodos e 56 disciplinas; Algoritmos e Programação, Banco de Dados e Engenharia de Software com aulas; uma aula crítica (`Chaves e restricoes`); simulado diagnóstico de Banco de Dados respondido pelos 6 alunos, com 6 percepções e o objeto `Bancos de dados` abaixo de 60% |
| Ambiente | A1 (montagem em memória) e A3 (primeira abertura) |
| Procedimento | Montar com `DadosIniciais.montar`; num banco novo, abrir o sistema e conferir as telas |
| Dependências | Matriz ENADE no banco (o simulado só é gravado com ela) |
| Automatizado em | `DadosIniciaisTest`; abertura conferida pelo roteiro |

### CT-19 Persistência ao fechar e abrir

| Campo | Conteúdo |
| --- | --- |
| Requisito | RNF1A |
| Nível e técnica | Integração com banco; regressão |
| Aspecto | Toda operação é gravada na hora; ao carregar o banco de novo, os dados voltam iguais |
| Entradas | As ações de cada aceite |
| Saídas esperadas | Os mesmos dados depois de `BancoDao.carregar()` |
| Ambiente | A2 |
| Procedimento | Cada aceite termina recarregando o banco e conferindo |
| Dependências | MySQL ativo |
| Automatizado em | `ContasEEstruturaIntegracaoTest`, `AdministradorIntegracaoTest`, `ProfessorAlunoMonitorIntegracaoTest`, `SimuladoEPlanoReforcoIntegracaoTest`, `PersistenciaIntegracaoTest` |

### CT-20 Validação do sistema pelos atores

| Campo | Conteúdo |
| --- | --- |
| Requisito | Todos |
| Nível e técnica | Sistema e validação |
| Aspecto | Cada ator consegue fazer a sua parte na interface, do login ao antes x depois |
| Entradas | Os usuários de demonstração |
| Saídas esperadas | Os critérios de aceitação do roteiro |
| Ambiente | A3 |
| Procedimento | Seguir `docs/ROTEIRO_VALIDACAO_SISTEMA.md` |
| Dependências | CT-18 |
| Automatizado em | Manual |

### CT-21 Configuração e diagnóstico da conexão

| Campo | Conteúdo |
| --- | --- |
| Requisito | ES 2 (persistência) |
| Nível e técnica | Unidade; caixa-preta |
| Aspecto | Configuração alinhada ao Compose e diagnóstico de indisponibilidade sem expor senha |
| Entradas | Valores de `Conexao`, `compose.yaml` e detalhe de falha de conexão |
| Saídas esperadas | Mesmo host, porta e banco; mensagem com MySQL, endereço e detalhe, sem senha |
| Ambiente | A1; não abre conexão com MySQL |
| Procedimento | Conferir URL e descrição da conexão e montar a mensagem de indisponibilidade |
| Dependências | `compose.yaml` |
| Automatizado em | `ConexaoTest`, `DiagnosticoBancoTest` |

### CT-22 Hora da mensagem

| Campo | Conteúdo |
| --- | --- |
| Requisito | RF8A, RF02 (Y) |
| Nível e técnica | Unidade; caixa-preta |
| Aspecto | Mensagem mostra hora, autor e conteúdo |
| Entradas | Uma mensagem de professor |
| Saídas esperadas | Hora no formato `HH:mm`; texto no formato `[hora] autor: conteúdo` |
| Ambiente | A1 |
| Procedimento | Criar a mensagem, validar a hora e comparar sua representação em texto |
| Dependências | Nenhuma |
| Automatizado em | `DataHoraTest` |

### CT-23 Ações só dentro da própria disciplina

| Campo | Conteúdo |
| --- | --- |
| Requisito | RN06, RN2A, RN01J |
| Nível e técnica | Integração sem banco; cenário inválido |
| Aspecto | O controller recusa ações de quem não tem vínculo com a disciplina, mesmo sem passar pela tela |
| Entradas | Aluno não matriculado, aula nula, aluno no chat da equipe, monitor e professor de outra disciplina, listagem de usuários pedida por não administrador, cadastro de monitor por professor não responsável |
| Saídas esperadas | `AcessoNegadoException` ou `DadoInvalidoException`; nenhum dado gravado; nenhuma conta de monitor criada |
| Ambiente | A1 |
| Procedimento | Chamar diretamente `FeedbackController`, `ChatController`, `MaterialController`, `UsuarioController` e `MonitoresDaMateriaController` com usuários sem vínculo |
| Dependências | `DadosDeTesteEmMemoria` |
| Automatizado em | `PermissoesDaDisciplinaSemBancoTest` |

### CT-24 Acesso recusado não trava a janela

| Campo | Conteúdo |
| --- | --- |
| Requisito | RN2A; ES 5 (mensagens de erro) |
| Nível e técnica | Sistema (interface); cenário inválido |
| Aspecto | Quando o controller recusa a abertura de uma tela, a janela mostra a tela de sem permissão e continua navegável |
| Entradas | Professor que não é responsável abre Resultados dos simulados de outra disciplina |
| Saídas esperadas | Centro com "Acesso nao permitido"; nenhum item de menu marcado; o menu continua abrindo outras telas |
| Ambiente | A1 com JavaFX |
| Procedimento | Abrir a `JanelaPrincipal`, entrar, abrir a disciplina alheia e o item, depois abrir outra tela |
| Dependências | `DadosDeTesteEmMemoria` |
| Automatizado em | `AcessoNegadoNaNavegacaoTest` |

### CT-25 Matriz ENADE da área do curso

| Campo | Conteúdo |
| --- | --- |
| Requisito | NF09; matriz por área |
| Nível e técnica | Unidade e integração com banco; cenário válido e inválido |
| Aspecto | A aula e a cobertura da matriz só usam objetos de Formação Geral ou da área do curso |
| Entradas | Objeto de Computação numa aula de Biologia; cobertura de disciplinas de EC e de BIO |
| Saídas esperadas | `RegraDeNegocioException` no vínculo; 32 objetos por disciplina (12 de Formação Geral e 20 da área) |
| Ambiente | A1 e A2 |
| Procedimento | Vincular o objeto pelo `AulaController`; consultar `PainelSimuladoDao.coberturaDaMatriz` em cada disciplina |
| Dependências | Base de demonstração carregada |
| Automatizado em | `AulaPorAreaSemBancoTest`, `CoberturaMatrizPorAreaIntegracaoTest` |
