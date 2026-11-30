# Dados de demonstracao da Unifesspa

Os arquivos `src/dados/demonstracao_ec.sql` e `src/dados/demonstracao_bio.sql` completam a demonstracao original na primeira abertura, quando ainda nao ha usuarios. Eles sao executados nessa ordem, cada um numa transacao propria. Edite-os antes de recriar o banco. Execute a configuracao MindDebug do IntelliJ ou a linha de comando com a raiz do projeto como diretorio de trabalho. Arquivo ausente e permitido. Alterar o arquivo nao altera um banco ja carregado.

Cada comando termina com `;` no fim da linha. Pode ocupar varias linhas. Use somente um comando por terminacao, comentarios em linhas proprias iniciadas por `--` e texto entre aspas simples (uma aspa no texto vira duas). Nao coloque comentarios depois do ponto e virgula. Nao use DDL, COMMIT ou ROLLBACK: a classe DadosDemonstracaoDao controla uma unica transacao de DML. Se algum comando falhar, todos os comandos do arquivo sao desfeitos e a mensagem informa o numero e o inicio do SQL. Corrija o arquivo e recrie o banco; a base original ja foi gravada antes dessa transacao.

Use chaves naturais nas subconsultas, nunca ids numericos fixos. Uma subconsulta precisa encontrar exatamente um registro. Para competencias, use codigo + edicao + fonte; para objetos, numero + edicao + fonte. Fontes de areas diferentes podem repetir esses valores. `fontes_normativas.area` deve ser exatamente igual a `cursos.area`; NULL identifica a fonte comum de Formacao Geral. A fonte de EC usa `Engenharia de Computacao`, conforme DadosIniciais. Nao use esse valor para cursos de outra area por conveniencia. `cursos.area` guarda a area do Enade do curso; cursos sem Enade usam o nome da propria area e nao tem fonte. Areas amplas como Ciencias Exatas nao identificam uma matriz especifica.

Os blocos seguintes formam um exemplo completo de formato, em ordem. Os nomes EXEMPLO sao marcadores para os autores substituirem pelos cursos e conteudos finais; nao constituem um novo curso na carga entregue. A carga real entregue usa Banco de Dados do curso EC existente, com uma aula, um material, dois itens e uma revisao tematica. Conteudo de aulas deve respeitar as disciplinas e fontes do projeto.

## Curso e periodos

```sql
-- Curso: escolha uma sigla unica e a area da sua matriz.
INSERT INTO cursos (nome,sigla,nivel,area,carga_horaria,coordenador)
VALUES ('Curso EXEMPLO','EXEMPLO','Graduacao','Area EXEMPLO',3000,'Coordenacao ficticia');
-- Inclua todos os periodos em ordem; aqui sao mostrados primeiro e ultimo.
INSERT INTO periodos (curso_id,numero,nome) VALUES ((SELECT id FROM cursos WHERE sigla='EXEMPLO'),1,'Primeiro periodo');
INSERT INTO periodos (curso_id,numero,nome) VALUES ((SELECT id FROM cursos WHERE sigla='EXEMPLO'),8,'Oitavo periodo');
```

## Usuario e professor ficticio

```sql
-- Identidade inteiramente ficticia. Senha comum da demonstracao: 1234.
INSERT INTO usuarios (nome,login,email,senha,perfil_id)
VALUES ('Docente Ficticio Exemplo','docente_exemplo','docente.exemplo.ficticio@unifesspa.edu.br','1234',(SELECT id FROM perfis WHERE nome='Professor'));
INSERT INTO professores (usuario_id,titulacao,area_atuacao)
VALUES ((SELECT id FROM usuarios WHERE login='docente_exemplo'),'Doutorado','Area EXEMPLO');
```

## Disciplina com professor

```sql
-- O codigo deve ser unico em todo o sistema.
INSERT INTO materias (periodo_id,nome,codigo,carga_horaria,professor_id)
VALUES ((SELECT id FROM periodos WHERE curso_id=(SELECT id FROM cursos WHERE sigla='EXEMPLO') AND numero=8),'Disciplina EXEMPLO','EX-D01',60,(SELECT id FROM usuarios WHERE login='docente_exemplo'));
-- A participacao permite ao professor localizar a disciplina nos menus.
INSERT INTO participantes (materia_id,usuario_id)
VALUES ((SELECT id FROM materias WHERE codigo='EX-D01'),(SELECT id FROM usuarios WHERE login='docente_exemplo'));
```

## Aula e material

```sql
-- descricao e o resumo: no maximo 500 caracteres. Texto completo fica no Markdown.
INSERT INTO aulas (materia_id,titulo,data_aula,descricao,media_esperada)
VALUES ((SELECT id FROM materias WHERE codigo='EX-D01'),'Topico EXEMPLO','2026-11-29','Resumo curto do topico.',7);
-- Material ligado a disciplina e a aula pelo titulo unico na disciplina.
INSERT INTO materiais (materia_id,titulo,tipo,referencia,autor_id,aula_id)
VALUES ((SELECT id FROM materias WHERE codigo='EX-D01'),'Topico EXEMPLO','Texto de aula','docs/aulas/exemplo/EX-D01/01-topico.md',(SELECT id FROM usuarios WHERE login='docente_exemplo'),(SELECT id FROM aulas WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND titulo='Topico EXEMPLO')); 
```

Crie tambem o arquivo `docs/aulas/<sigla-curso>/<codigo-disciplina>/<nn>-<topico>.md` antes de validar. Use a sigla em minusculas nas pastas e mantenha o caminho exatamente igual a referencia. O material aparece na disciplina; aula_id aponta para a aula correspondente. Use um titulo de aula unico na disciplina para a subconsulta. A coluna e opcional para preservar materiais gerais e antigos. Materiais antigos como links externos continuam permitidos; materiais de texto de aula devem apontar para arquivos existentes em docs/aulas/.

## Fonte normativa, competencias e objetos

```sql
-- Somente se o curso tiver ENADE. Cadastre uma fonte identificavel pelo titulo e area.
-- Rascunho significa que o conteudo normativo ainda precisa ser conferido.
INSERT INTO fontes_normativas (titulo,url,situacao,observacao,data_verificacao,area)
VALUES ('Matriz EXEMPLO 2026','https://www.gov.br/inep/','Rascunho','Substituir pela referencia oficial da area.','2026-11-29','Area EXEMPLO');
INSERT INTO competencias_enade (edicao,componente,codigo,descricao,fonte_id)
VALUES (2026,'Componente Especifico','EX1','Descricao da competencia.',(SELECT id FROM fontes_normativas WHERE titulo='Matriz EXEMPLO 2026' AND area='Area EXEMPLO'));
INSERT INTO objetos_conhecimento (edicao,componente,numero,descricao,fonte_id)
VALUES (2026,'Componente Especifico',1,'Topico EXEMPLO',(SELECT id FROM fontes_normativas WHERE titulo='Matriz EXEMPLO 2026' AND area='Area EXEMPLO'));
```

Para Formacao Geral, reutilize a fonte e os registros existentes (area NULL). Na subconsulta da competencia, use `(SELECT ce.id FROM competencias_enade ce INNER JOIN fontes_normativas f ON f.id=ce.fonte_id WHERE ce.codigo='FG1' AND ce.edicao=2026 AND f.area IS NULL)`; para o objeto, use `(SELECT o.id FROM objetos_conhecimento o INNER JOIN fontes_normativas f ON f.id=o.fonte_id WHERE o.numero=1 AND o.edicao=2026 AND o.componente='Formacao Geral' AND f.area IS NULL)`. Nao crie uma matriz especifica se o curso nao tiver ENADE: use classificacao de Formacao Geral quando cadastrar itens, pois o esquema exige competencia e objeto. Competencia e objeto do mesmo item devem ter o mesmo componente. Os componentes validos sao `Formacao Geral` e `Componente Especifico`. Fontes aceitam `Rascunho`, `Vigente`, `Substituida`.

## Item objetivo e cinco alternativas

```sql
-- Dificuldades: Facil, Medio ou Dificil. Aprovado permite publicar o simulado.
INSERT INTO itens_avaliacao (materia_id,autor_id,tipo,competencia_id,objeto_id,dificuldade,texto_base,enunciado,fonte,aprovado)
VALUES ((SELECT id FROM materias WHERE codigo='EX-D01'),(SELECT id FROM usuarios WHERE login='docente_exemplo'),'Objetiva',
(SELECT ce.id FROM competencias_enade ce INNER JOIN fontes_normativas f ON f.id=ce.fonte_id WHERE ce.codigo='EX1' AND ce.edicao=2026 AND f.area='Area EXEMPLO' AND f.titulo='Matriz EXEMPLO 2026'),
(SELECT o.id FROM objetos_conhecimento o INNER JOIN fontes_normativas f ON f.id=o.fonte_id WHERE o.numero=1 AND o.edicao=2026 AND f.area='Area EXEMPLO' AND f.titulo='Matriz EXEMPLO 2026'),
'Facil','Contexto do problema.','Enunciado EXEMPLO unico na disciplina.','Autoria ficticia',TRUE);
-- Alternativa A: justificativa obrigatoria, exatamente uma correta.
INSERT INTO alternativas_item (item_id,letra,texto,justificativa,correta)
VALUES ((SELECT id FROM itens_avaliacao WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND enunciado='Enunciado EXEMPLO unico na disciplina.'),'A','Resposta A','Explicacao da resposta A.',TRUE);
-- Alternativa B: justificativa obrigatoria, exatamente uma correta.
INSERT INTO alternativas_item (item_id,letra,texto,justificativa,correta)
VALUES ((SELECT id FROM itens_avaliacao WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND enunciado='Enunciado EXEMPLO unico na disciplina.'),'B','Resposta B','Explicacao da resposta B.',FALSE);
-- Alternativa C: justificativa obrigatoria, exatamente uma correta.
INSERT INTO alternativas_item (item_id,letra,texto,justificativa,correta)
VALUES ((SELECT id FROM itens_avaliacao WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND enunciado='Enunciado EXEMPLO unico na disciplina.'),'C','Resposta C','Explicacao da resposta C.',FALSE);
-- Alternativa D: justificativa obrigatoria, exatamente uma correta.
INSERT INTO alternativas_item (item_id,letra,texto,justificativa,correta)
VALUES ((SELECT id FROM itens_avaliacao WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND enunciado='Enunciado EXEMPLO unico na disciplina.'),'D','Resposta D','Explicacao da resposta D.',FALSE);
-- Alternativa E: justificativa obrigatoria, exatamente uma correta.
INSERT INTO alternativas_item (item_id,letra,texto,justificativa,correta)
VALUES ((SELECT id FROM itens_avaliacao WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND enunciado='Enunciado EXEMPLO unico na disciplina.'),'E','Resposta E','Explicacao da resposta E.',FALSE);
```

Enunciados usados como chave devem ser unicos na disciplina. Cada item objetivo tem exatamente cinco alternativas A-E, uma correta e justificativa em todas. Limites: texto_base 1500, enunciado 1000, fonte 300, texto da alternativa 300, justificativa 500 caracteres.

## Simulados e questoes

Situacoes validas no esquema: `Rascunho`, `Publicado`, `Encerrado`. Use `Publicado` para o aluno acessar. Finalidades validas: `Diagnostico`, `Revisao tematica`, `Simulado completo`, `Reavaliacao`, `Vale nota`. ENADE e parte do titulo, nao uma finalidade adicional.

O simulado ENADE do curso fica em uma disciplina do ultimo periodo (neste exemplo EX-D01), com finalidade `Simulado completo` e titulo que identifica o curso. Essa e a solucao mais simples porque simulados exigem materia_id e os menus ja funcionam por disciplina. Cadastre as questoes desse simulado no banco dessa disciplina, mesmo quando revisarem outros topicos do curso, e matricule os alunos nessa disciplina para eles acessarem. Nao ha simulado diretamente ligado a curso no esquema.

```sql
-- Revisao de um topico.
INSERT INTO simulados (materia_id,titulo,finalidade,situacao,data_criacao)
VALUES ((SELECT id FROM materias WHERE codigo='EX-D01'),'Revisao: Topico EXEMPLO','Revisao tematica','Publicado','2026-11-29');
-- Revisao de toda a disciplina.
INSERT INTO simulados (materia_id,titulo,finalidade,situacao,data_criacao)
VALUES ((SELECT id FROM materias WHERE codigo='EX-D01'),'Revisao da disciplina EXEMPLO','Simulado completo','Publicado','2026-11-29');
-- ENADE do curso hospedado na disciplina do ultimo periodo.
INSERT INTO simulados (materia_id,titulo,finalidade,situacao,data_criacao)
VALUES ((SELECT id FROM materias WHERE codigo='EX-D01'),'ENADE do curso EXEMPLO','Simulado completo','Publicado','2026-11-29');
-- Repita para todos os itens, com ordem 1, 2, 3... sem repeticoes.
INSERT INTO questoes_simulado (simulado_id,item_id,ordem)
VALUES ((SELECT id FROM simulados WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND titulo='Revisao: Topico EXEMPLO'),(SELECT id FROM itens_avaliacao WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND enunciado='Enunciado EXEMPLO unico na disciplina.'),1);
-- Repita para todos os itens, com ordem 1, 2, 3... sem repeticoes.
INSERT INTO questoes_simulado (simulado_id,item_id,ordem)
VALUES ((SELECT id FROM simulados WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND titulo='Revisao da disciplina EXEMPLO'),(SELECT id FROM itens_avaliacao WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND enunciado='Enunciado EXEMPLO unico na disciplina.'),1);
-- Repita para todos os itens, com ordem 1, 2, 3... sem repeticoes.
INSERT INTO questoes_simulado (simulado_id,item_id,ordem)
VALUES ((SELECT id FROM simulados WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND titulo='ENADE do curso EXEMPLO'),(SELECT id FROM itens_avaliacao WHERE materia_id=(SELECT id FROM materias WHERE codigo='EX-D01') AND enunciado='Enunciado EXEMPLO unico na disciplina.'),1);
```

Para matricular um aluno ja cadastrado, insira em participantes usando materia_id por codigo e usuario_id por login. Sem matricula, o aluno nao ve a disciplina. Nao deixe simulados sem questoes.

## Validacao e origem dos recursos

Compile src e test e execute `dao.DadosDemonstracaoIntegracaoTest` com MySQL ativo depois da primeira carga, a partir da raiz. O teste confere alternativas, justificativas, simulados, professores, areas e os arquivos de texto. Os demais testes continuam obrigatorios.

Scanner + File e tratamento com finally: POO aula 1.9. Classes, metodos e listas: POO 1.2 e 1.8. SELECT, subconsultas, JOIN e agregacao: BD 8 e Silberschatz, capitulo 3 (leitura indicada). Chaves, integridade e transacoes seguem BD 6/8 e bibliografia obrigatoria de BD. Testes com main e AssertionError seguem o padrao do projeto e ES 7. Nao foram adicionadas bibliotecas.

## Historico de dois anos

`src/dados/demonstracao_historico.sql` e o terceiro arquivo, executado depois de EC e BIO. Acrescenta uso ficticio de 03/02/2025 a 30/11/2026; nao substitui DadosIniciais nem os dois scripts anteriores. As cinco aulas originais que ja tinham feedbacks conservam suas notas e medias, inclusive a aula critica de Chaves e restricoes. A senha das contas novas e `1234`.

### Premissas e limites do modelo

- `periodos` representa um semestre letivo para cada periodo curricular, sem uma turma separada por semestre. Os metadados atuais sao 2026.2, de 17/08 a 19/12/2026. Titulos das aulas, simulados e grupos identificam a oferta historica; `participantes` conserva a uniao das matriculas das ofertas. Por isso a participacao de 60-90% e calculada sobre os alunos daquela oferta historica, e nao sobre essa uniao exibida pelo modelo atual.
- Ha 34 ingressantes ficticios por curso/ano de 2022 a 2026, alem das contas preservadas (40 ingressantes de EC e 36 de BIO em 2026, considerando o roteiro). Matriculas novas: `2022300` a `2022333`, e assim por ano, para EC; `2022400` a `2022433`, e assim por ano, para BIO. Os nomes sao combinacoes inventadas de prenomes e sobrenomes brasileiros, incluindo nomes comuns no Para; eventual coincidencia e acidental. Todos os emails novos usam `@minddebug.edu.br`.
- `usuarios` nao possui data de criacao. Assim, os veteranos sao importados em 03/02/2025, com ano de ingresso registrado no texto do log; contas de ingressantes de 2025 e 2026 tem evento de criacao no inicio real do semestre, 10/03/2025 e 09/03/2026. Nao se atribui uma data inexistente de cadastro a matriculas de 2022-2024. O ano de ingresso nao significa uso do sistema antes de fevereiro de 2025.
- A permanencia decresce por coorte e semestre. Os afastamentos/trancamentos ficticios sao contas com `ativo=FALSE` e evento de desativacao no log. Nao recebem novas participacoes depois desse evento. Frequencia, reprovacao, nota final e trancamento academico propriamente dito sao lacunas do modelo: nao foram inventadas colunas nem resultados escolares.
- Quatro monitores novos sao veteranos do ingresso de 2023, com matricula, registro em estudantes e monitores e perfil de acesso Monitor. Cada um atende duas disciplinas, em dias diferentes. O modelo Java usa um unico perfil por conta: esses monitores nao sao usados como autores de feedback ou entregas nas cargas novas.
- Feedback nao possui data propria: a verificacao temporal usa a data da aula. Respostas objetivas e discursivas nao possuem data propria: usa-se a data de inicio da participacao. Atividades tambem nao possuem data de criacao: os eventos `Criar atividade` no log identificam curso, disciplina, grupo e titulo, permitindo comparar a entrega com sua criacao. A ausencia de entrega significa membro do grupo sem linha em entregas_atividade; nao significa automaticamente falta ou reprovacao.
- As ofertas de periodo impar ocorrem no primeiro semestre regular e as de periodo par no segundo. Ha oito encontros de acompanhamento, aproximadamente quinzenais, por oferta, sem tentar representar todas as horas de aula do curso. Um encontro por oferta fica sem coleta; os demais variam entre critico (media abaixo de 4), regular (de 4 a menos de 7) e satisfatorio (7 ou mais). A maior parte e regular/satisfatoria; comentarios incluem textos vazios. As aulas originais preservadas podem ter datas de fim de semana, conforme os scripts anteriores; essa regra nao foi estendida as novas aulas.
- Os simulados historicos reutilizam itens autorais existentes, com alternativas corretas e distratores variados: probabilidades de acerto menores nos itens dificeis. Diagnostico e reavaliacao usam os mesmos itens para a comparacao por objeto; o reforco eleva a probabilidade de acerto, sem tornar todas as respostas corretas. Ha 14 planos concluidos com reavaliacao posterior a abertura e um plano novo aberto em Redes de Computadores em 2026.2; o roteiro original para abertura de plano permanece disponivel. Entregas incluem pontuais, atrasadas e ausentes; candidaturas e pedidos incluem estados resolvidos e pendentes. Pedidos aceitos/recusados representam a resolucao permitida pelo esquema, que nao possui estado Concluido para pedidos de monitoria.

### Calendario e fontes

Os semestres regulares usados sao 10/03-12/07 e 25/08-20/12 em 2025, e 09/03-11/07 e 17/08-19/12 em 2026, conforme os calendarios da CRCA: [Resolucao 806/2024, calendario 2025](https://crca.unifesspa.edu.br/images/calendario_academico/Calendario_Academico_2025-RESOLUO_N_806_DE_17_DE_OUTUBRO_DE_2024.pdf) e [calendario academico 2026](https://crca.unifesspa.edu.br/images/CALEND%C3%81RIO_ACAD%C3%8AMICO.pdf). Os periodos regulares 2 e 4 da universidade correspondem aqui a 1 e 2 do ano. O calendario de 2026.2 ainda termina em dezembro, mas nenhum evento de uso novo ultrapassa 30/11/2026.

As novas aulas excluem sabados, domingos, os feriados nacionais (incluindo 20/11 e Paixao de Cristo), Carnaval e Corpus Christi. Por cautela tambem excluem 02/10 e datas locais/estaduais (05/04, 07/06 e 15/08), sem atribuir a 02/10 a condicao de feriado nacional. Referencias: [Portaria MGI 9.783/2024, calendario 2025](https://www.gov.br/inpe/pt-br/repositorio-de-arquivos/cogrh-informa_007-anexo-portaria-mgi-no-9-783-de-27-de-dezembro-de-2024.pdf) e [calendario federal 2026](https://agenciagov.ebc.com.br/noticias/202512/confira-o-calendario-oficial-de-feriados-nacionais-e-pontos-facultativos-em-2026). Eventos administrativos e mensagens nao representam aulas.

### Geracao e verificacao

O gerador Python autorizado para esta tarefa fica em `tmp/generate_history.py`, com `tmp/emit_history_v2.py` e `tmp/snapshot.json`, que descreve as chaves naturais da base preservada. `tmp/` esta ignorado pelo Git; somente o SQL resultante e versionado. Semente fixa: `20250203`. Executar o gerador duas vezes sobre o mesmo snapshot produz o mesmo arquivo. Nao e necessario Python para iniciar o sistema. A carga otimizada usa INSERT ... SELECT com ate 512 linhas por bloco derivado de SELECT ... UNION ALL, terminacao `;` no fim da linha e JOINs pelas chaves naturais. Os blocos mantem a disciplina fixa e compartilham os JOINs de curso, periodo, disciplina, aula, usuario, item e participacao; referencias normativas pequenas continuam resolvidas uma vez por bloco. Competencias/objetos reutilizados sao filtrados pela fonte, edicao e area. Recursos SQL: BD 8 e operacoes de strings, JOIN, UNION ALL e subconsultas de Silberschatz, capitulo 3. O gerador e ferramenta externa descartavel, nao uma dependencia do projeto.

`dao.HistoricoDemonstracaoIntegracaoTest` confere as 40 tabelas, a presenca das contas historicas, matricula dos autores de feedback, datas nao futuras, cronologia de atividades e planos, limites das notas e pertencimento das questoes e alternativas aos simulados. `dao.DadosDemonstracaoIntegracaoTest` continua conferindo areas, itens e arquivos de aula. A primeira carga deve ser testada em banco vazio separado, sem apagar o MySQL compartilhado.

### Resultado da carga validada em 30/11/2026

O MySQL principal respondeu a `SELECT 1` antes do teste. Foi criado o container temporario `minddebug-teste` (MySQL 8.4, porta 3307) e somente seu banco foi recriado para testar a carga integral. Uma copia de Conexao compilada em `tmp/` apontou os testes para 3307; `src/util/Conexao.java` nao foi alterado. Compilacao integral de src e test com JDK 26.0.1: sem erros. No banco isolado passaram DadosDemonstracaoIntegracaoTest e HistoricoDemonstracaoIntegracaoTest.

No principal foram executados os **35 testes**, com **34 aprovados**; somente HistoricoDemonstracaoIntegracaoTest falhou (`Tabela sem dados: pedidos_monitoria`), pois o banco compartilhado ainda contem apenas a carga anterior, com 46 usuarios, e nao recebeu o historico. Os demais testes, inclusive o de integridade da base original, passaram. O banco principal nao foi recriado nem recebeu este SQL durante a verificacao; para repetir o bootstrap completo nele, a recriacao fica com o coordenador, apos coordenar com o agente do grafico. Os resultados por classe estao em `tmp/tests-principal.json`. O container temporario foi removido ao terminar a verificacao.

Bootstrap completo medido (esquema vazio, DadosIniciais, tres arquivos, recarregamento do modelo e verificacao de integridade, sem renderizar a janela): **132,62 s**. A medicao anterior, so com a base preservada e os dois arquivos originais, foi **81,63 s**; uma execucao separada somente do historico levou **69,27 s**. Os valores nao sao aditivos, pois as medicoes tem processos e caches diferentes. **A meta de aproximadamente 30 s nao foi atingida neste ambiente.** Os INSERTs em lotes evitam um comando por linha, mas a base original e o carregador foram preservados conforme o escopo autorizado.

Na primeira versao, a reprodutibilidade foi conferida pelo SHA-256 `4d0d7f63a398727bd26a791efde10d80e6e7fdcd93336207ee667d8769de2ce2`; o SQL tinha 17.368.323 bytes e 49.941 linhas. A versao otimizada mantem os mesmos dados e ocupa 5.516.042 bytes no checkout Windows, com 582 INSERTs. O gerador, snapshot, copias compiladas e resultados detalhados ficam apenas em tmp.

Os indicadores validados incluem 818 aulas satisfatorias, 379 regulares, 256 criticas e 161 sem dados; nenhuma disciplina com aulas ficou sem feedback. Ha 360 entregas no prazo, 90 atrasadas e 90 ausentes, estas ultimas contadas pelos membros dos grupos sem entrega. O log cobre os 22 meses entre fevereiro de 2025 e novembro de 2026. Nenhuma aula nova cai em fim de semana. A aula original Chaves e restricoes continua critica, com media 3,50.

Tres historias para apresentar (percentuais de acerto nas respostas objetivas do mesmo grupo antes/depois):

1. EC, Banco de Dados em 2025.2: aula critica, grupo com monitor veterano, tres atividades e plano concluido; diagnostico de 46,67% e reavaliacao de 73,33%, ganho de 26,66 pontos percentuais.
2. BIO, Biologia Celular em 2026.1: dificuldades na interpretacao dos conceitos, pratica orientada e plano concluido; 50,00% antes e 80,00% depois, ganho de 30 pontos percentuais.
3. EC, Redes de Computadores: o grupo de 2025.2 avancou de 36,67% para 75,00% apos o reforco; em 2026.2 ha outro diagnostico, com 40,00%, cujo plano continua aberto, permitindo comparar um caso encerrado e uma intervencao em andamento.

Contagens apos a carga integral, antes de testes que criam registros temporarios:

| Tabela | Linhas |
|---|---:|
| alternativas_item | 705 |
| atividades | 45 |
| aulas | 1614 |
| aulas_objetos | 41 |
| candidaturas_monitoria | 45 |
| chats | 246 |
| competencias_enade | 10 |
| cursos | 2 |
| entregas_atividade | 450 |
| estudantes | 348 |
| feedbacks | 31750 |
| fontes_normativas | 4 |
| grupos_estudo | 16 |
| grupos_estudo_alunos | 182 |
| grupos_estudo_monitores | 16 |
| horarios_monitor | 9 |
| itens_avaliacao | 145 |
| log_auditoria | 2169 |
| materiais | 28 |
| materias | 105 |
| mensagens | 3212 |
| monitores | 5 |
| notas_criterio | 492 |
| objetos_conhecimento | 52 |
| participacoes_simulado | 354 |
| participantes | 5965 |
| pedidos_monitoria | 90 |
| percepcoes_simulado | 354 |
| perfis | 4 |
| perfis_permissoes | 12 |
| periodos | 18 |
| permissoes | 8 |
| planos_reforco | 15 |
| professores | 36 |
| questoes_simulado | 299 |
| respostas_discursivas | 126 |
| respostas_objetivas | 1770 |
| simulados | 62 |
| usuarios | 386 |
| versao_esquema | 1 |

### Otimizacao da carga historica

O gerador passou a emitir INSERT ... SELECT com JOINs e tabelas derivadas de SELECT ... UNION ALL, mantendo a semente `20250203`. A disciplina e constante por bloco; as linhas derivadas carregam as chaves naturais de aula, usuario, grupo, atividade, simulado, item e alternativa. JOINs iguais sao compartilhados entre colunas do mesmo comando. A compactacao de oito linhas SQL por linha fisica reduz as copias de String realizadas pelo leitor existente. O arquivo final possui 582 INSERTs e 5.516.042 bytes no checkout Windows, contra 17.368.323 bytes da primeira versao.

O compose configura `--innodb-flush-log-at-trx-commit=2` para o banco de desenvolvimento: o log e gravado no disco a cada segundo, favorecendo a primeira carga. O banco principal nao foi recriado nem reconfigurado durante estes testes. Todas as medicoes e comparacoes usaram `minddebug-teste`, porta 3307, com Conexao compilada apenas em tmp; esse container foi removido ao terminar.

Medicao com o mesmo ponto de entrada do coordenador: `new BancoDao().carregar()` seguido de `new SistemaMindDebug(banco)`, em banco recriado, sem a janela JavaFX:

| Cenario nesta worktree | Tempo |
|---|---:|
| Base com EC/BIO, historico ausente, flush=1 | 35,36 s |
| Historico antigo isolado, flush=1 | 83,32 s |
| Base com EC/BIO, historico ausente, flush=2 | 24,50 s |
| Abertura completa com SQL antigo, flush=2 | 108,13 s |
| Base original apenas, flush=2, medicao final | 28,94 s |
| Historico otimizado isolado, flush=2 | 25,17 s |
| Abertura completa com SQL otimizado, flush=2, medicao final | 57,25 s |

O historico isolado ficou aproximadamente 70% mais rapido; na comparacao de abertura completa com flush=2, a reducao foi de aproximadamente 47%. **A meta de 25 s para a abertura completa nao foi atingida nesta worktree.** O coordenador mediu anteriormente 7 s na base original, 18,6 s com EC/BIO e 66 s com o historico antigo; nesta sessao a base original sozinha levou 28,94 s, demonstrando variacao entre os ambientes/medicoes. E necessario repetir a medicao no ambiente do coordenador para avaliar a meta de 25 s; estes resultados nao a comprovam.

Prova de equivalencia: primeiro foi carregada a versao antiga e salva uma copia da base anterior ao historico; depois essa mesma base foi restaurada e recebeu o SQL otimizado. As **40 contagens e fingerprints de conteudo foram identicas**, incluindo todas as colunas, com ids AUTO_INCREMENT normalizados e FKs substituidas pelo fingerprint da linha referenciada. Tambem foram identicos COUNT(*) e SUM(nota) nos **1.453 grupos de feedback por curso, disciplina e aula**. O gerador ainda reconstitui o SQL antigo com os valores gerados e exige igualdade textual, normalizando apenas CRLF/LF.

- SHA-256 global das 40 tabelas normalizadas, antigo e novo: `ee22c64473d03f8326e3ab234e530d4699286ee09f6d9f14980bfd486128265c`.
- SHA-256 dos COUNT/SUM de feedbacks por aula, antigo e novo: `daf8fd7e6ec7d5cb07c9336e6418aad9908bfd61e2cd0d37c75029be9779b488`.
- Evidencias locais: `tmp/checksum-old.json` e `tmp/checksum-new.json`; comparador `tmp/checksum.py` e execucao `tmp/compare.py`.

DadosDemonstracaoIntegracaoTest e HistoricoDemonstracaoIntegracaoTest passaram no banco temporario com o SQL final. `docker compose config --quiet` e `git diff --check` tambem passaram. Nenhuma coluna, tabela, regra de negocio ou dado gerado foi alterado nesta otimizacao.
