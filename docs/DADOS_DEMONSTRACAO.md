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
