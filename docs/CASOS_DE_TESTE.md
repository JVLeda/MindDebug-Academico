# Casos de teste

Casos de teste no formato da aula 7 de Engenharia de Software: identificacao, nivel e tecnica, aspecto testado, entradas, saidas esperadas, ambiente, procedimento e dependencias, com cenario valido e invalido. Quase todos estao automatizados em classes da pasta `test`; a coluna "Automatizado em" indica a classe. O que depende da interface grafica e conferido pelo `docs/ROTEIRO_VALIDACAO_SISTEMA.md`.

## Niveis e tecnicas

- **Unidade:** classes do modelo e o `Validador`, sem banco (`test/model`, `test/util`, `test/excecao`).
- **Integracao:** controller e DAO juntos, sem banco, com recusas que acontecem antes do DAO (`test/controller`), e com o MySQL real (`test/dao`, classes `...IntegracaoTest`), conferindo depois de carregar o banco de novo.
- **Sistema e validacao:** o roteiro de validacao, seguido na interface com os usuarios de demonstracao.
- **Caixa-preta:** particionamento de equivalencia e valor-limite nas entradas numericas e nos formatos (secao seguinte).
- **Regressao:** a bateria inteira roda depois de cada alteracao; nenhuma fase foi commitada com teste falhando.

## Ambientes

| Codigo | Ambiente |
| --- | --- |
| A1 | JDK 22 ou mais novo, JavaFX SDK 24.0.2 e o projeto compilado (`docs/AMBIENTE_LOCAL.md`). Sem MySQL. |
| A2 | A1 mais o MySQL ativo (`docker compose up -d`), com as tabelas na versao atual do esquema. Os testes criam os proprios dados (siglas e logins `TESTE...`) e apagam tudo no fim. |
| A3 | A2 mais a aplicacao aberta com os dados de demonstracao (banco novo). |

Cada classe de teste tem um `main`: roda com `java -cp "<classes>;src/lib/mysql-connector-j-9.3.0.jar" <pacote.Classe>`. Saida sem erro e codigo 0 significam que passou; um `AssertionError` com "FALHOU: ..." diz qual verificacao falhou.

## Particionamento de equivalencia e valor-limite

| Entrada | Classe valida | Classes invalidas | Valores-limite testados | Automatizado em |
| --- | --- | --- | --- | --- |
| Nota do feedback e de cada criterio da rubrica | inteiro de 0 a 10 | menor que 0; maior que 10 | -1 (recusa), 0 (aceita), 10 (aceita), 11 (recusa) | `ValidadorTest`, `Fase5SemBancoTest` |
| Carga horaria do curso e da disciplina | inteiro maior que 0 | 0; negativo; texto com letra; vazio | -1 e 0 (recusa), 1 (aceita) | `ValidadorTest` |
| Media esperada da aula | decimal de 0 a 10 | menor que 0; maior que 10 | -0,1 (recusa), 0 e 10 (aceita), 10,1 (recusa) | `ValidadorTest` |
| Semestre | 1 ou 2 | qualquer outro numero | 0 e 3 (recusa), 1 e 2 (aceita) | `ValidadorTest` |
| Data | `dd/mm/aaaa` existente | dia ou mes sem zero, ano com 2 digitos, letras, data inexistente, vazio | 29/02/2028 (aceita, ano bissexto) | `ValidadorTest` |
| Percepcao do simulado (dificuldade e preparo) | inteiro de 1 a 5 | menor que 1; maior que 5 | 0 (recusa), 1 e 5 (aceita), 6 (recusa) | `ValidadorTest`, `Fase5SemBancoTest` |
| Alternativas da questao objetiva | cinco alternativas (A a E), uma correta | menos de cinco; nenhuma correta; duas corretas; fora de ordem | 2 alternativas (recusa); indice da correta -1 (recusa) | `Fase5SemBancoTest`, `ExcecoesTest` |
| Percepcoes para mostrar o resumo | 5 ou mais | 0 a 4 | 4 (nao mostra), 5 (mostra) | `Fase5SemBancoTest` |
| Acertos da turma no objeto (sugestao de reforco) | menor que 60% entra na sugestao | 60% ou mais nao entra; sem respostas nao entra | 60% (fica fora), 57% (entra), 0% (entra) | `Fase5SemBancoTest` |

## Casos

### CT-01 Login com usuario e senha

| Campo | Conteudo |
| --- | --- |
| Requisito | RF01H, RF1A, RN1A |
| Nivel e tecnica | Integracao; caixa-preta |
| Aspecto | O login identifica o usuario e recusa senha errada e conta desativada |
| Entradas | Valido: login `prof` com a senha certa. Invalido: login `prof` com senha errada; conta desativada |
| Saidas esperadas | Valido: devolve o professor. Invalido: `AcessoNegadoException` e a mensagem "Login ou senha invalidos." |
| Ambiente | A1 (senha) e A2 (conta desativada) |
| Procedimento | Chamar `AutenticacaoController.fazerLogin` com cada entrada |
| Dependencias | Dados de demonstracao em memoria (`DadosDeTesteEmMemoria`) |
| Automatizado em | `ControllersPorAtorTest`, `AceiteFase1IntegracaoTest` |

### CT-02 Troca de senha no primeiro acesso

| Campo | Conteudo |
| --- | --- |
| Requisito | RN02J |
| Nivel e tecnica | Integracao com banco; caixa-preta |
| Aspecto | Conta criada pelo administrador exige troca de senha; a nova senha nao pode ser igual a atual |
| Entradas | Valido: conta nova e senha nova diferente. Invalido: senha nova igual a atual; confirmacao diferente |
| Saidas esperadas | Valido: troca gravada e a marca de troca obrigatoria some. Invalido: mensagem de recusa e a senha nao muda |
| Ambiente | A2 |
| Procedimento | Criar a conta pelo `UsuarioController`, recarregar o banco e conferir a marca; tentar as trocas pelo `AutenticacaoController` |
| Dependencias | CT-01 |
| Automatizado em | `AceiteFase1IntegracaoTest`, `AceiteFase3IntegracaoTest`, `ControllersPorAtorTest` |

### CT-03 E-mail e login unicos

| Campo | Conteudo |
| --- | --- |
| Requisito | RN02J, ES 2 |
| Nivel e tecnica | Integracao com banco; particionamento (e-mail novo x repetido) |
| Aspecto | Nao existem duas contas com o mesmo e-mail ou login |
| Entradas | Valido: e-mail novo. Invalido: e-mail ja cadastrado |
| Saidas esperadas | Valido: conta gravada. Invalido: recusa com mensagem; nenhuma conta nova no banco |
| Ambiente | A2 |
| Procedimento | Cadastrar duas contas com o mesmo e-mail e contar as contas no banco |
| Dependencias | Restricao `UNIQUE` da tabela `usuarios` |
| Automatizado em | `AceiteFase1IntegracaoTest`, `UsuarioDaoIntegracaoTest` |

### CT-04 Curso com disciplinas nao e excluido

| Campo | Conteudo |
| --- | --- |
| Requisito | RF04J, ES 2 |
| Nivel e tecnica | Integracao com banco; cenario valido e invalido |
| Aspecto | A exclusao de curso respeita as disciplinas ligadas a ele |
| Entradas | Valido: curso sem disciplinas. Invalido: curso com uma disciplina |
| Saidas esperadas | Valido: curso apagado. Invalido: `RegraDeNegocioException` e o curso continua no banco |
| Ambiente | A2 |
| Procedimento | Criar o curso, o periodo e a disciplina; tentar excluir; apagar a disciplina e excluir de novo |
| Dependencias | Chaves estrangeiras de `periodos` e `materias` |
| Automatizado em | `AceiteFase1IntegracaoTest`, `EstruturaAcademicaDaoIntegracaoTest` |

### CT-05 Administrador nao altera conteudo pedagogico

| Campo | Conteudo |
| --- | --- |
| Requisito | RN01J, RN2A |
| Nivel e tecnica | Integracao sem banco; cenario invalido |
| Aspecto | O administrador nao registra feedback, nao apaga material nem mensagem de outra pessoa e nao cria aula, grupo, questao, simulado ou plano |
| Entradas | Usuario `admin` chamando cada acao do professor e do aluno |
| Saidas esperadas | `AcessoNegadoException` em todas; nada muda em memoria; o DAO nao e chamado |
| Ambiente | A1 |
| Procedimento | Chamar os controllers com o administrador e conferir a recusa e os dados |
| Dependencias | `DadosDeTesteEmMemoria` (ids afastados: se o DAO fosse chamado, o banco recusaria) |
| Automatizado em | `ControllersPorAtorTest`, `Fase4SemBancoTest`, `Fase5SemBancoTest` |

### CT-06 Matriz de permissoes so restringe

| Campo | Conteudo |
| --- | --- |
| Requisito | RF05J |
| Nivel e tecnica | Integracao sem banco e com banco |
| Aspecto | Desmarcar uma permissao bloqueia a acao; marcar nao da a um perfil o que ele nao pode fazer |
| Entradas | Valido: tirar `CADASTRAR_MONITOR` e `MODERAR_CONTEUDO` do professor. Invalido: dar `GERENCIAR_MATERIA` ao aluno; tirar `GERENCIAR_ESTRUTURA` do administrador |
| Saidas esperadas | O professor sem a permissao e recusado; o aluno com a permissao a mais continua sem gerenciar a materia; a permissao de gestao do administrador nao e tirada |
| Ambiente | A1 e A2 |
| Procedimento | Alterar a matriz pelo `PermissaoController` e tentar as acoes; no banco, gravar e recarregar a matriz |
| Dependencias | Tabelas `perfis_permissoes` e `permissoes` |
| Automatizado em | `AdministradorSemBancoTest`, `PermissoesEAuditoriaDaoIntegracaoTest` |

### CT-07 Feedback de entendimento

| Campo | Conteudo |
| --- | --- |
| Requisito | RF01 (Y), RN3A |
| Nivel e tecnica | Unidade e integracao; valor-limite |
| Aspecto | O aluno registra uma nota de 0 a 10 por aula; uma nova nota substitui a anterior; so a media da turma e mostrada |
| Entradas | Valido: notas 0, 5 e 10; segunda nota na mesma aula. Invalido: -1 e 11 |
| Saidas esperadas | Valido: um feedback por aluno na aula, com a ultima nota. Invalido: "Nota deve estar entre 0 e 10." |
| Ambiente | A1 e A2 |
| Procedimento | Registrar pelo `FeedbackController`; recarregar o banco e conferir a nota |
| Dependencias | Aluno matriculado na disciplina |
| Automatizado em | `ValidadorTest`, `AulaIntervencaoPedagogicaTest`, `AceiteFase4IntegracaoTest` |

### CT-08 Alerta de aula abaixo da media esperada

| Campo | Conteudo |
| --- | --- |
| Requisito | RF3A |
| Nivel e tecnica | Unidade; valor-limite em torno da media esperada |
| Aspecto | A aula com media abaixo da esperada entra no alerta; o status e Critico, Regular, Satisfatorio ou Sem dados |
| Entradas | Media esperada 8 com medias da turma 8, 7, 5 e 4; medias esperadas 10, 2 e 0 nos extremos; aula sem feedback |
| Saidas esperadas | 8: Satisfatorio, sem alerta. 7 e 5: Regular, com alerta (5 e o limite: tres pontos abaixo da esperada). 4: Critico. Sem feedback: Sem dados, sem alerta |
| Ambiente | A1 |
| Procedimento | Montar a aula com os feedbacks e ler `getStatusAula()` e `precisaAcaoDeReforco()` |
| Dependencias | `Aula.FAIXA_REGULAR` = 3 |
| Automatizado em | `AulaStatusTest`, `AulaIntervencaoPedagogicaTest`, `AceiteFase4IntegracaoTest` |

### CT-09 Monitores e horarios

| Campo | Conteudo |
| --- | --- |
| Requisito | RF4A, RF05H |
| Nivel e tecnica | Integracao sem banco; cenario valido e invalido |
| Aspecto | O mesmo monitor nao entra duas vezes na disciplina; horarios do mesmo monitor nao se sobrepoem |
| Entradas | Valido: terca 08:00 a 10:00. Invalido: o mesmo monitor de novo; terca 09:00 a 11:00; horario que termina antes de comecar |
| Saidas esperadas | Valido: o horario aparece na disciplina e para o monitor. Invalido: `RegraDeNegocioException` ou `DadoInvalidoException` |
| Ambiente | A1 |
| Procedimento | Chamar `MonitoresDaMateriaController` e `HorarioMonitorController` |
| Dependencias | Monitor enturmado na disciplina |
| Automatizado em | `Fase4SemBancoTest`, `HorarioMonitorTest` |

### CT-10 Atividades dos grupos

| Campo | Conteudo |
| --- | --- |
| Requisito | RF6A, RF04 (Y) |
| Nivel e tecnica | Integracao com banco |
| Aspecto | O aluno entrega e pode trocar a entrega ate ela ser avaliada; o grupo com atividade nao e excluido |
| Entradas | Valido: duas entregas antes da avaliacao. Invalido: entrega depois da nota; excluir o grupo |
| Saidas esperadas | Valido: fica a ultima entrega, depois avaliada com nota 9. Invalido: recusa; grupo continua |
| Ambiente | A2 |
| Procedimento | Seguir o aceite da fase 4 e recarregar o banco |
| Dependencias | Grupo com o aluno |
| Automatizado em | `AceiteFase4IntegracaoTest`, `Fase4SemBancoTest` |

### CT-11 Banco de questoes

| Campo | Conteudo |
| --- | --- |
| Requisito | NF02 |
| Nivel e tecnica | Unidade e integracao; particionamento e valor-limite nas alternativas |
| Aspecto | A questao e classificada pela matriz e so e aprovada completa; questao usada em simulado nao e excluida |
| Entradas | Valido: objetiva com 5 alternativas e a C correta; discursiva com enunciado completo. Invalido: 2 alternativas; sem correta; competencia de um componente e objeto de outro; sem dificuldade; enunciado curto |
| Saidas esperadas | Valido: questao gravada em rascunho e depois aprovada. Invalido: recusa com mensagem, nada gravado |
| Ambiente | A1 e A2 |
| Procedimento | Chamar o `BancoDeQuestoesController`; no banco, tentar excluir a questao que esta num simulado |
| Dependencias | Matriz ENADE cadastrada (NF01) |
| Automatizado em | `Fase5SemBancoTest`, `ExcecoesTest`, `AceiteFase5IntegracaoTest` |

### CT-12 Simulado publicado fica fixo

| Campo | Conteudo |
| --- | --- |
| Requisito | NF03 |
| Nivel e tecnica | Unidade e integracao; cenario valido e invalido |
| Aspecto | So questao aprovada entra; simulado vazio nao e publicado; publicado nao muda questoes nem finalidade |
| Entradas | Valido: duas questoes aprovadas e publicar. Invalido: questao em rascunho; publicar vazio; retirar questao depois de publicar |
| Saidas esperadas | Valido: situacao Publicado. Invalido: `RegraDeNegocioException`; o simulado nao muda |
| Ambiente | A1 e A2 |
| Procedimento | Chamar o `SimuladoController` |
| Dependencias | CT-11 |
| Automatizado em | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |

### CT-13 Resposta do aluno ao simulado

| Campo | Conteudo |
| --- | --- |
| Requisito | NF04, RN3A |
| Nivel e tecnica | Integracao sem banco e com banco |
| Aspecto | Cada resposta e gravada na hora e pode ser trocada ate finalizar; o relatorio e so do aluno |
| Entradas | Valido: marcar A, trocar para B, responder a discursiva, finalizar. Invalido: responder depois de finalizar; responder pela participacao de outro; alternativa de outra questao; texto numa objetiva; simulado em rascunho; professor respondendo |
| Saidas esperadas | Valido: fica a B; relatorio com 0% e as justificativas. Invalido: recusa e nenhuma resposta muda |
| Ambiente | A1 e A2 |
| Procedimento | Chamar o `SimuladoAlunoController`; recarregar o banco e conferir as respostas |
| Dependencias | CT-12; aluno matriculado |
| Automatizado em | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |

### CT-14 Correcao da discursiva pela rubrica

| Campo | Conteudo |
| --- | --- |
| Requisito | NF05 |
| Nivel e tecnica | Integracao; valor-limite |
| Aspecto | Os quatro criterios recebem nota de 0 a 10; a nota da questao e a media; so se corrige resposta de quem finalizou |
| Entradas | Valido: 8, 6, 6 e 8. Invalido: um criterio com 11; um criterio faltando; resposta de quem nao finalizou |
| Saidas esperadas | Valido: nota 7 e o comentario gravados. Invalido: `DadoInvalidoException`; a resposta continua sem correcao |
| Ambiente | A1 e A2 |
| Procedimento | Chamar `SimuladoController.corrigirDiscursiva` |
| Dependencias | CT-13 |
| Automatizado em | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |

### CT-15 Painel de resultados e percepcao

| Campo | Conteudo |
| --- | --- |
| Requisito | NF06, NF07, RN3A |
| Nivel e tecnica | Integracao com banco (consultas agregadas); valor-limite na percepcao |
| Aspecto | O painel mostra so numeros da turma; quem ve: professor, monitores e administrador |
| Entradas | Uma resposta errada (B) na questao com a C correta; uma percepcao. Invalido: o aluno abrindo o painel |
| Saidas esperadas | Por objeto: 1 resposta e 0 acertos. Distribuicao: A com 0 escolhas, B com 1, C marcada correta. Cobertura: 32 objetos, 31 sem questao. Percepcao escondida com menos de 5 respostas. Aluno: `AcessoNegadoException` |
| Ambiente | A2 |
| Procedimento | Chamar o `ResultadosSimuladoController` com o monitor e com o aluno |
| Dependencias | CT-13 |
| Automatizado em | `AceiteFase5IntegracaoTest`, `Fase5SemBancoTest` |

### CT-16 Ciclo do plano de reforco

| Campo | Conteudo |
| --- | --- |
| Requisito | NF08, NF09, NF10 |
| Nivel e tecnica | Integracao com banco; valor-limite na meta de 60% |
| Aspecto | O objeto abaixo da meta e sugerido; o plano liga aula e grupo; a reavaliacao mede o antes x depois |
| Entradas | Diagnostico com 0% no objeto; reavaliacao com 100%. Invalido: diagnostico em rascunho; diagnostico sem questao do objeto; segundo plano aberto para o mesmo objeto; reavaliacao igual ao diagnostico; aula de outra disciplina |
| Saidas esperadas | Plano concluido com antes 0%, depois 100% e ganho de 100 pontos; painel do administrador com o plano concluido. Invalido: `RegraDeNegocioException` e o plano nao muda |
| Ambiente | A1 e A2 |
| Procedimento | Chamar o `PlanoReforcoController` depois dos casos CT-11 a CT-14; recarregar o banco |
| Dependencias | CT-11 a CT-14 |
| Automatizado em | `Fase5SemBancoTest`, `AceiteFase5IntegracaoTest` |

### CT-17 Esquema e script do banco

| Campo | Conteudo |
| --- | --- |
| Requisito | ES 2 (persistencia), NF01 |
| Nivel e tecnica | Unidade |
| Aspecto | O script `src/MindDebugBD.sql` tem o mesmo esquema do codigo; as restricoes e os dados fixos estao la |
| Entradas | `EsquemaBanco` e o script |
| Saidas esperadas | 40 tabelas; mesmas colunas e restricoes; 3 fontes, 8 competencias e 32 objetos da matriz |
| Ambiente | A1 |
| Procedimento | Comparar o texto do script com os comandos do esquema |
| Dependencias | Nenhuma |
| Automatizado em | `ScriptBancoTest`, `EsquemaBancoTest` |

### CT-18 Dados de demonstracao

| Campo | Conteudo |
| --- | --- |
| Requisito | Fase 6 (demonstracao) |
| Nivel e tecnica | Unidade e sistema |
| Aspecto | O banco novo abre com tudo o que a apresentacao precisa |
| Entradas | Banco vazio |
| Saidas esperadas | 9 usuarios (administrador, professor, monitor e 6 alunos); grade de 10 periodos e 56 disciplinas; Algoritmos e Programacao, Banco de Dados e Engenharia de Software com aulas; uma aula critica ("Chaves e restricoes"); simulado diagnostico de Banco de Dados respondido pelos 6 alunos, com 6 percepcoes e o objeto "Bancos de dados" abaixo de 60% |
| Ambiente | A1 (montagem em memoria) e A3 (primeira abertura) |
| Procedimento | Montar com `DadosIniciais.montar`; num banco novo, abrir o sistema e conferir as telas |
| Dependencias | Matriz ENADE no banco (o simulado so e gravado com ela) |
| Automatizado em | `DadosIniciaisTest`; abertura conferida pelo roteiro |

### CT-19 Persistencia ao fechar e abrir

| Campo | Conteudo |
| --- | --- |
| Requisito | RNF1A |
| Nivel e tecnica | Integracao com banco; regressao |
| Aspecto | Toda operacao e gravada na hora; ao carregar o banco de novo, os dados voltam iguais |
| Entradas | As acoes de cada aceite |
| Saidas esperadas | Os mesmos dados depois de `BancoDao.carregar()` |
| Ambiente | A2 |
| Procedimento | Cada aceite termina recarregando o banco e conferindo |
| Dependencias | MySQL ativo |
| Automatizado em | `AceiteFase1IntegracaoTest`, `AceiteFase3IntegracaoTest`, `AceiteFase4IntegracaoTest`, `AceiteFase5IntegracaoTest`, `PersistenciaIntegracaoTest` |

### CT-20 Validacao do sistema pelos atores

| Campo | Conteudo |
| --- | --- |
| Requisito | Todos |
| Nivel e tecnica | Sistema e validacao |
| Aspecto | Cada ator consegue fazer a sua parte na interface, do login ao antes x depois |
| Entradas | Os usuarios de demonstracao |
| Saidas esperadas | Os criterios de aceitacao do roteiro |
| Ambiente | A3 |
| Procedimento | Seguir `docs/ROTEIRO_VALIDACAO_SISTEMA.md` |
| Dependencias | CT-18 |
| Automatizado em | Manual |
