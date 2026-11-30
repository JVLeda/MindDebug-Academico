# Tópico 3 — Projeto relacional e consultas SQL

## Objetivos

- Traduzir associações do domínio em tabelas e restrições.
- Construir consultas SQL com junção e agregação.
- Conferir resultados considerando ausência e multiplicidade de associações.

## Conceitos centrais

O projeto lógico relacional transforma decisões conceituais em tabelas, colunas e restrições. Uma entidade costuma originar uma relação, mas o mapeamento depende de identificadores e associações. Um relacionamento muitos para muitos normalmente exige uma tabela associativa. Nela ficam as referências às entidades participantes e os atributos próprios da associação. O projeto não se resume a listar campos: deve deixar claro quais estados são permitidos e quais precisam ser recusados.

SQL inclui comandos de definição e manipulação de dados. CREATE TABLE descreve estruturas e restrições. INSERT acrescenta registros, UPDATE modifica valores e DELETE remove linhas. SELECT consulta dados. Cada comando precisa ser usado de acordo com seu efeito. Remover linhas de uma tabela não é o mesmo que remover sua definição. Uma condição WHERE ausente em uma alteração pode ampliar seu alcance para todos os registros, por isso o conjunto afetado deve ser conferido antes da operação.

Uma consulta simples escolhe expressões no SELECT, indica fontes no FROM e pode filtrar linhas no WHERE. Ao combinar tabelas, a condição de junção estabelece quais registros correspondem. Uma junção entre pedidos e clientes por identificador do cliente associa cada pedido ao titular correto. Esquecer essa condição pode produzir combinações sem significado, multiplicando linhas e comprometendo cálculos posteriores.

A junção interna mantém correspondências entre as relações. Uma junção externa à esquerda preserva linhas da relação esquerda mesmo quando não há correspondência à direita, preenchendo os campos ausentes com nulos. Essa diferença é essencial quando queremos listar disciplinas ainda sem matrículas ou clientes sem pedidos. Trocar a posição das tabelas ou filtrar uma coluna da direita de forma inadequada pode alterar quais ausências continuam representadas.

Agregações resumem conjuntos de linhas. COUNT conta ocorrências, SUM soma valores e AVG calcula uma média sobre valores não nulos. GROUP BY define grupos com base em atributos. Uma contagem deve esclarecer o que está contando: linhas do resultado, identificadores não nulos ou valores distintos. Após uma junção externa, COUNT(*) inclui a linha preservada de um grupo sem correspondências, enquanto COUNT do identificador da tabela direita não a conta como uma associação existente.

A verificação de consultas exige dados de teste com diferentes quantidades de associações. Inclua uma entidade sem relacionamentos, outra com uma associação e outra com várias. Calcule o resultado esperado antes de executar. Se duas tabelas de detalhes forem juntadas simultaneamente, confira se ocorre multiplicação entre seus registros. Uma consulta pode executar sem erro de sintaxe e ainda responder de forma incorreta à pergunta apresentada.

## Exemplos

### Exemplo 1: pedidos de cada cliente

```sql
SELECT c.nome, p.id
FROM clientes c
INNER JOIN pedidos p ON p.cliente_id = c.id;
```

Cada pedido é combinado com o cliente indicado pela referência. Clientes sem pedidos não aparecem nessa consulta. Isso é apropriado se a pergunta pedir apenas os pares existentes, mas insuficiente para um relatório que precise incluir toda a base de clientes.

### Exemplo 2: contar também quem não tem pedidos

```sql
SELECT c.id, c.nome, COUNT(p.id)
FROM clientes c
LEFT JOIN pedidos p ON p.cliente_id = c.id
GROUP BY c.id, c.nome;
```

Para clientes com dois, um e nenhum pedido, o resultado esperado é 2, 1 e 0. Conta-se p.id porque sua ausência representa a falta de pedido. Esse pequeno conjunto permite verificar tanto a preservação dos clientes quanto a semântica da contagem.

## Síntese

Projeto relacional transforma regras em estruturas e restrições.  
Definir, inserir, alterar, remover e consultar têm efeitos distintos.  
Condições de junção expressam associações entre registros.  
Junção externa preserva ausências quando isso é necessário.  
Agregações dependem do grupo e da expressão contada.  
Testes com zero, uma e várias associações revelam erros semânticos.

## Para estudar mais

- DATE, C. J.; VIEIRA, D. Introdução a sistemas de banco de dados. 8. ed. Campus, 2004.
- ELMASRI, R.; NAVATHE, S. B. Sistemas de banco de dados. 4. ed. Pearson Addison-Wesley, 2005.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
