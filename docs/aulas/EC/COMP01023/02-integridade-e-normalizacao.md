# Tópico 2 — Integridade, álgebra relacional e normalização

## Objetivos

- Aplicar chaves primárias e estrangeiras a um esquema.
- Distinguir seleção, projeção e junção na álgebra relacional.
- Reconhecer dependências e decompor relações sem perder significado.

## Conceitos centrais

No modelo relacional, uma relação organiza tuplas sobre um conjunto de atributos. Cada atributo possui um domínio de valores admitidos. Na representação usual de tabelas, uma linha corresponde a uma tupla e uma coluna a um atributo. A ordem física das linhas não determina seu significado. Por isso, consultas que exigem uma ordem de apresentação devem declará-la, em vez de depender da sequência em que os dados foram inseridos.

Uma chave candidata é um conjunto mínimo de atributos capaz de identificar unicamente cada tupla. A chave primária é uma candidata escolhida para exercer esse papel principal no esquema. Ela não pode conter valores nulos e deve ser única. Um identificador artificial pode facilitar referências, mas não elimina outras regras de unicidade do domínio, como a proibição de duas contas com o mesmo login.

Uma chave estrangeira estabelece uma referência entre dados relacionados. Seu valor não nulo deve corresponder a uma chave referenciada existente. Assim, um pedido não pode apontar para um cliente inexistente quando a restrição está corretamente definida. A chave estrangeira não torna automaticamente seu próprio valor único: vários pedidos podem pertencer ao mesmo cliente. A nulidade e a obrigatoriedade dessa referência dependem das regras especificadas.

A álgebra relacional oferece operações para produzir novas relações a partir de relações existentes. Seleção filtra tuplas que satisfazem uma condição. Projeção escolhe atributos. Junção combina tuplas conforme uma condição de associação. Essas operações são diferentes, embora possam ser encadeadas em uma consulta. Projetar nome e selecionar média maior que sete, por exemplo, são etapas com efeitos distintos sobre a estrutura e o conteúdo do resultado.

Normalização utiliza dependências entre atributos para analisar redundâncias e anomalias. Uma dependência funcional X determina Y significa que, em estados válidos da relação, tuplas com o mesmo X não podem discordar em Y. Essa afirmação é uma regra do domínio, e não uma conclusão segura baseada em poucas linhas observadas. Se o código de uma disciplina determina seu nome, repetir esse nome em cada matrícula pode tornar atualizações inconsistentes.

A decomposição em relações menores procura preservar informações e permitir a reconstrução sem combinações indevidas. Na segunda forma normal, analisam-se dependências parciais de atributos não primos em relação a chaves candidatas compostas. Na terceira forma normal, verifica-se cada dependência não trivial: o determinante deve ser superchave ou o atributo determinado deve ser primo. Em exercícios introdutórios com uma chave simples, isso costuma aparecer como a retirada de dependências transitivas entre atributos não chave.

## Exemplos

### Exemplo 1: referência válida

Em Cliente(id, nome) e Pedido(id, cliente_id), um cliente de id 12 pode possuir vários pedidos. A inserção de pedido com cliente_id igual a 99 deve ser recusada se o cliente 99 não existir e a chave estrangeira estiver ativa. Criar uma chave primária em Pedido.id não resolve essa referência: ela identifica o pedido, sem verificar seu cliente.

### Exemplo 2: evitar nomes repetidos por matrícula

Considere Matricula(aluno_id, disciplina_id, nome_disciplina, nota), com chave composta por aluno_id e disciplina_id. Se disciplina_id determina nome_disciplina, o nome depende apenas de parte da chave composta. Separe Disciplina(disciplina_id, nome_disciplina) e Matricula(aluno_id, disciplina_id, nota). Uma alteração de nome passa a ocorrer em um único registro da disciplina, enquanto as notas continuam associadas à matrícula correta.

## Síntese

Relações reúnem tuplas sobre atributos com domínios.  
Chaves primárias identificam sem duplicidade ou nulidade.  
Chaves estrangeiras mantêm referências não nulas válidas.  
Seleção filtra tuplas; projeção escolhe atributos.  
Dependências funcionais representam regras do domínio.  
Normalização busca reduzir redundância sem perder informação.

## Para estudar mais

- DATE, C. J.; VIEIRA, D. Introdução a sistemas de banco de dados. 8. ed. Campus, 2004.
- ELMASRI, R.; NAVATHE, S. B. Sistemas de banco de dados. 4. ed. Pearson Addison-Wesley, 2005.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
